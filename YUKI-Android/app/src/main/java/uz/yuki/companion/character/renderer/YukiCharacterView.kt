package uz.yuki.companion.character.renderer

import android.content.Context
import android.graphics.Canvas
import android.view.View
import uz.yuki.companion.character.live2d.HitZone
import uz.yuki.companion.character.live2d.Live2DRenderer
import uz.yuki.companion.character.live2d.YukiParameterFrame

/**
 * Lightweight transparent View hosting the active [Live2DRenderer].
 * Used inside both the WindowManager floating overlay and the in-app Compose preview.
 */
class YukiCharacterView(
    context: Context,
    private val renderer: Live2DRenderer = YukiProceduralPlaceholderRenderer()
) : View(context) {

    private var currentFrame: YukiParameterFrame = YukiParameterFrame()
    private var characterAlpha: Float = 1.0f

    init {
        setWillNotDraw(false)
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
    }

    fun updateFrame(frame: YukiParameterFrame, alpha: Float = 1.0f) {
        currentFrame = frame
        characterAlpha = alpha
        invalidate()
    }

    fun hitTestLocal(x: Float, y: Float): HitZone {
        if (width <= 0 || height <= 0) return HitZone.NONE
        return renderer.hitTest((x / width).coerceIn(0f, 1f), (y / height).coerceIn(0f, 1f))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        renderer.resize(w, h)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        renderer.render(canvas, currentFrame, characterAlpha)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        renderer.release()
    }
}
