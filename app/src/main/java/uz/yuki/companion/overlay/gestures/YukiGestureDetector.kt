package uz.yuki.companion.overlay.gestures

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.ViewConfiguration
import uz.yuki.companion.character.live2d.HitZone
import kotlin.math.abs

class YukiGestureDetector(
    context: Context,
    private val hitTestProvider: (Float, Float) -> HitZone,
    private val onSingleTap: (HitZone) -> Unit,
    private val onDoubleTap: (HitZone) -> Unit,
    private val onLongPress: () -> Unit,
    private val onDragStart: () -> Unit,
    private val onDragMove: (dx: Float, dy: Float, vx: Float, vy: Float) -> Unit,
    private val onDragEnd: () -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private val baseTouchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val doubleTapTimeout = ViewConfiguration.getDoubleTapTimeout().toLong()
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()

    private var sensitivity = 0.7f
    private var downRawX = 0f
    private var downRawY = 0f
    private var downLocalX = 0f
    private var downLocalY = 0f
    private var lastRawX = 0f
    private var lastRawY = 0f
    private var lastEventTime = 0L

    private var isDragging = false
    private var longPressTriggered = false
    private var lastTapTime = 0L
    private var pendingSingleTap: Runnable? = null

    private val longPressRunnable = Runnable {
        if (!isDragging) {
            longPressTriggered = true
            pendingSingleTap?.let { handler.removeCallbacks(it) }
            onLongPress()
        }
    }

    fun setSensitivity(value: Float) {
        sensitivity = value.coerceIn(0.2f, 1.0f)
    }

    fun onTouchEvent(event: MotionEvent): Boolean {
        val touchSlop = baseTouchSlop * (1.5f - sensitivity * 0.7f)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = event.rawX
                downRawY = event.rawY
                downLocalX = event.x
                downLocalY = event.y
                lastRawX = event.rawX
                lastRawY = event.rawY
                lastEventTime = event.eventTime
                isDragging = false
                longPressTriggered = false
                handler.removeCallbacks(longPressRunnable)
                handler.postDelayed(longPressRunnable, longPressTimeout)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val totalDx = event.rawX - downRawX
                val totalDy = event.rawY - downRawY
                if (!isDragging && (abs(totalDx) > touchSlop || abs(totalDy) > touchSlop)) {
                    isDragging = true
                    handler.removeCallbacks(longPressRunnable)
                    pendingSingleTap?.let { handler.removeCallbacks(it) }
                    onDragStart()
                }
                if (isDragging) {
                    val dx = event.rawX - lastRawX
                    val dy = event.rawY - lastRawY
                    val dtMs = (event.eventTime - lastEventTime).coerceAtLeast(1L)
                    val vx = dx / dtMs * 16f
                    val vy = dy / dtMs * 16f
                    lastRawX = event.rawX
                    lastRawY = event.rawY
                    lastEventTime = event.eventTime
                    onDragMove(dx, dy, vx, vy)
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(longPressRunnable)
                if (isDragging) {
                    isDragging = false
                    onDragEnd()
                    return true
                }
                if (longPressTriggered) {
                    return true
                }

                val zone = hitTestProvider(downLocalX, downLocalY)
                val now = event.eventTime
                if (now - lastTapTime <= doubleTapTimeout) {
                    pendingSingleTap?.let { handler.removeCallbacks(it) }
                    lastTapTime = 0L
                    onDoubleTap(zone)
                } else {
                    lastTapTime = now
                    val tapTask = Runnable { onSingleTap(zone) }
                    pendingSingleTap = tapTask
                    handler.postDelayed(tapTask, doubleTapTimeout)
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(longPressRunnable)
                pendingSingleTap?.let { handler.removeCallbacks(it) }
                if (isDragging) {
                    isDragging = false
                    onDragEnd()
                }
                return true
            }
        }
        return false
    }
}
