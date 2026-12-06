package uz.yuki.companion.character.live2d

import android.graphics.Canvas

enum class HitZone {
    HEAD,
    BODY,
    NONE
}

enum class RendererBackend {
    CUBISM_SDK_NATIVE,
    PROCEDURAL_DEVELOPMENT_PLACEHOLDER
}

interface Live2DRenderer {
    val backend: RendererBackend
    fun initialize(width: Int, height: Int)
    fun resize(width: Int, height: Int)
    fun render(canvas: Canvas, frame: YukiParameterFrame, alpha: Float)
    fun hitTest(normX: Float, normY: Float): HitZone
    fun release()
}
