package uz.yuki.companion.overlay.manager

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import uz.yuki.companion.character.live2d.HitZone
import uz.yuki.companion.character.live2d.YukiParameterFrame
import uz.yuki.companion.character.renderer.YukiCharacterView
import uz.yuki.companion.overlay.gestures.YukiGestureDetector

/**
 * Manages the WindowManager floating character overlay, speech bubble,
 * long-press quick menu, minimize pill, and edge-snapping persistence.
 */
class OverlayWindowManager(
    private val context: Context,
    private val onSingleTap: (HitZone) -> Unit,
    private val onDoubleTap: (HitZone) -> Unit,
    private val onDragStart: () -> Unit,
    private val onDragVelocity: (Float, Float) -> Unit,
    private val onDragEnd: (finalX: Int, finalY: Int) -> Unit,
    private val onQuickMenuAction: (QuickMenuAction) -> Unit
) {
    enum class QuickMenuAction {
        OPEN_CHAT,
        MINIMIZE,
        SLEEP_TOGGLE,
        HIDE_OVERLAY
    }

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var rootContainer: FrameLayout? = null
    private var characterView: YukiCharacterView? = null
    private var bubbleView: TextView? = null
    private var quickMenuView: LinearLayout? = null
    private var minimizedPill: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var isAttached = false
    private var isMinimized = false
    private var currentScale = 1.0f
    private var currentAlpha = 1.0f
    private var screenWidth = 1080
    private var screenHeight = 2200

    private val hideBubbleRunnable = Runnable {
        bubbleView?.visibility = View.GONE
    }

    private val gestureDetector = YukiGestureDetector(
        context = context,
        hitTestProvider = { x, y -> characterView?.hitTestLocal(x, y) ?: HitZone.NONE },
        onSingleTap = { zone ->
            quickMenuView?.visibility = View.GONE
            onSingleTap(zone)
        },
        onDoubleTap = { zone ->
            quickMenuView?.visibility = View.GONE
            onDoubleTap(zone)
        },
        onLongPress = { toggleQuickMenu() },
        onDragStart = {
            quickMenuView?.visibility = View.GONE
            onDragStart()
        },
        onDragMove = { dx, dy, vx, vy ->
            moveBy(dx.toInt(), dy.toInt())
            onDragVelocity(vx, vy)
        },
        onDragEnd = {
            snapToBoundsIfNeeded()
            val lp = layoutParams
            if (lp != null) {
                onDragEnd(lp.x, lp.y)
            }
        }
    )

    @SuppressLint("ClickableViewAccessibility")
    fun attach(initialX: Int, initialY: Int, scale: Float, alpha: Float, minimized: Boolean) {
        if (isAttached) return
        refreshScreenMetrics()
        currentScale = scale
        currentAlpha = alpha
        isMinimized = minimized

        val baseWidth = (dpToPx(170) * scale).toInt()
        val baseHeight = (dpToPx(230) * scale).toInt()

        val container = FrameLayout(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
        }

        val charView = YukiCharacterView(context).apply {
            setOnTouchListener { _, event -> gestureDetector.onTouchEvent(event) }
        }

        val bubble = TextView(context).apply {
            visibility = View.GONE
            setTextColor(Color.parseColor("#0D2B45"))
            textSize = 12f
            setPadding(dpToPx(10), dpToPx(6), dpToPx(10), dpToPx(6))
            background = GradientDrawable().apply {
                setColor(Color.argb(238, 245, 250, 255))
                cornerRadius = dpToPx(14).toFloat()
                setStroke(dpToPx(1), Color.parseColor("#90CAF9"))
            }
        }

        val menu = buildQuickMenu()
        val pill = TextView(context).apply {
            text = "❄ YUKI"
            setTextColor(Color.parseColor("#0D47A1"))
            textSize = 12f
            setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
            background = GradientDrawable().apply {
                setColor(Color.argb(235, 227, 242, 253))
                cornerRadius = dpToPx(20).toFloat()
                setStroke(dpToPx(1), Color.parseColor("#4FC3F7"))
            }
            visibility = if (minimized) View.VISIBLE else View.GONE
            setOnClickListener {
                setMinimized(false)
                onQuickMenuAction(QuickMenuAction.MINIMIZE)
            }
        }

        container.addView(
            charView,
            FrameLayout.LayoutParams(baseWidth, baseHeight, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        )
        container.addView(
            bubble,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
        )
        container.addView(
            menu,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        container.addView(
            pill,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )

        if (minimized) {
            charView.visibility = View.GONE
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            if (minimized) WindowManager.LayoutParams.WRAP_CONTENT else baseWidth + dpToPx(24),
            if (minimized) WindowManager.LayoutParams.WRAP_CONTENT else baseHeight + dpToPx(44),
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX.coerceIn(0, (screenWidth - baseWidth).coerceAtLeast(0))
            y = initialY.coerceIn(0, (screenHeight - baseHeight).coerceAtLeast(0))
        }

        windowManager.addView(container, params)
        rootContainer = container
        characterView = charView
        bubbleView = bubble
        quickMenuView = menu
        minimizedPill = pill
        layoutParams = params
        isAttached = true
    }

    fun detach() {
        if (!isAttached) return
        mainHandler.removeCallbacks(hideBubbleRunnable)
        runCatching { windowManager.removeView(rootContainer) }
        rootContainer = null
        characterView = null
        bubbleView = null
        quickMenuView = null
        minimizedPill = null
        layoutParams = null
        isAttached = false
    }

    fun updateFrame(frame: YukiParameterFrame) {
        if (!isAttached || isMinimized) return
        characterView?.updateFrame(frame, currentAlpha)
    }

    fun updateAppearance(scale: Float, alpha: Float, sensitivity: Float) {
        currentScale = scale
        currentAlpha = alpha
        gestureDetector.setSensitivity(sensitivity)
        if (!isAttached || isMinimized) return

        val baseWidth = (dpToPx(170) * scale).toInt()
        val baseHeight = (dpToPx(230) * scale).toInt()
        characterView?.layoutParams = FrameLayout.LayoutParams(
            baseWidth, baseHeight, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        )
        layoutParams?.let { lp ->
            lp.width = baseWidth + dpToPx(24)
            lp.height = baseHeight + dpToPx(44)
            runCatching { windowManager.updateViewLayout(rootContainer, lp) }
        }
    }

    fun setMinimized(minimized: Boolean) {
        isMinimized = minimized
        if (!isAttached) return
        characterView?.visibility = if (minimized) View.GONE else View.VISIBLE
        minimizedPill?.visibility = if (minimized) View.VISIBLE else View.GONE
        quickMenuView?.visibility = View.GONE
        bubbleView?.visibility = View.GONE

        val baseWidth = (dpToPx(170) * currentScale).toInt()
        val baseHeight = (dpToPx(230) * currentScale).toInt()
        layoutParams?.let { lp ->
            lp.width = if (minimized) WindowManager.LayoutParams.WRAP_CONTENT else baseWidth + dpToPx(24)
            lp.height = if (minimized) WindowManager.LayoutParams.WRAP_CONTENT else baseHeight + dpToPx(44)
            runCatching { windowManager.updateViewLayout(rootContainer, lp) }
        }
    }

    fun showSpeechBubble(text: String, durationMs: Long = 3800L) {
        if (!isAttached || isMinimized) return
        mainHandler.removeCallbacks(hideBubbleRunnable)
        bubbleView?.apply {
            this.text = text
            visibility = View.VISIBLE
        }
        mainHandler.postDelayed(hideBubbleRunnable, durationMs)
    }

    fun getCurrentNormX(): Float {
        val lp = layoutParams ?: return 0.5f
        val maxX = (screenWidth - lp.width).coerceAtLeast(1)
        return (lp.x.toFloat() / maxX).coerceIn(0f, 1f)
    }

    fun stepHorizontalTowards(targetNormX: Float, speedPx: Int): Boolean {
        val lp = layoutParams ?: return false
        if (!isAttached || isMinimized) return false
        refreshScreenMetrics()
        val maxX = (screenWidth - lp.width).coerceAtLeast(1)
        val targetX = (targetNormX.coerceIn(0f, 1f) * maxX).toInt()
        val diff = targetX - lp.x
        if (kotlin.math.abs(diff) <= speedPx) {
            lp.x = targetX
            runCatching { windowManager.updateViewLayout(rootContainer, lp) }
            return false
        }
        lp.x += if (diff > 0) speedPx else -speedPx
        runCatching { windowManager.updateViewLayout(rootContainer, lp) }
        return true
    }

    private fun moveBy(dx: Int, dy: Int) {
        val lp = layoutParams ?: return
        lp.x += dx
        lp.y += dy
        runCatching { windowManager.updateViewLayout(rootContainer, lp) }
    }

    private fun snapToBoundsIfNeeded() {
        val lp = layoutParams ?: return
        refreshScreenMetrics()
        lp.x = lp.x.coerceIn(-lp.width / 4, (screenWidth - lp.width * 3 / 4).coerceAtLeast(0))
        lp.y = lp.y.coerceIn(0, (screenHeight - lp.height).coerceAtLeast(0))
        runCatching { windowManager.updateViewLayout(rootContainer, lp) }
    }

    private fun toggleQuickMenu() {
        val menu = quickMenuView ?: return
        menu.visibility = if (menu.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun buildQuickMenu(): LinearLayout {
        val menu = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8))
            background = GradientDrawable().apply {
                setColor(Color.argb(245, 255, 255, 255))
                cornerRadius = dpToPx(14).toFloat()
                setStroke(dpToPx(1), Color.parseColor("#81D4FA"))
            }
        }
        val items = listOf(
            "Suhbat" to QuickMenuAction.OPEN_CHAT,
            "Kichraytirish" to QuickMenuAction.MINIMIZE,
            "Uyqu rejimi" to QuickMenuAction.SLEEP_TOGGLE,
            "Yashirish" to QuickMenuAction.HIDE_OVERLAY
        )
        items.forEach { (label, action) ->
            val btn = TextView(context).apply {
                text = label
                setTextColor(Color.parseColor("#0D47A1"))
                textSize = 13f
                setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6))
                setOnClickListener {
                    menu.visibility = View.GONE
                    onQuickMenuAction(action)
                }
            }
            menu.addView(btn)
        }
        return menu
    }

    private fun refreshScreenMetrics() {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getMetrics(metrics)
        screenWidth = metrics.widthPixels
        screenHeight = metrics.heightPixels
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
}
