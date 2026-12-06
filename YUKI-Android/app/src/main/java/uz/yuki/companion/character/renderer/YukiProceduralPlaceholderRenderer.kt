package uz.yuki.companion.character.renderer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import uz.yuki.companion.character.live2d.HitZone
import uz.yuki.companion.character.live2d.Live2DRenderer
import uz.yuki.companion.character.live2d.RendererBackend
import uz.yuki.companion.character.live2d.YukiParameterFrame
import kotlin.math.abs

/**
 * Clearly labeled Temporary Development Placeholder Renderer.
 *
 * Unlike a static PNG, this renderer is 100% parameter-driven by [YukiParameterFrame]
 * (breathing, blinking, eye tracking, blush, mouth, head tilt, arm/leg articulation,
 * and spring-physics hair/skirt sway) so every animation, gesture, and behavior system
 * can be tested live before dropping in the exported Live2D `.moc3` + `libLive2DCubismCore.so`.
 */
class YukiProceduralPlaceholderRenderer : Live2DRenderer {

    override val backend: RendererBackend = RendererBackend.PROCEDURAL_DEVELOPMENT_PLACEHOLDER

    private var viewWidth = 360
    private var viewHeight = 480

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(145, 13, 71, 161)
        textSize = 18f
        textAlign = Paint.Align.CENTER
    }

    override fun initialize(width: Int, height: Int) {
        viewWidth = width.coerceAtLeast(1)
        viewHeight = height.coerceAtLeast(1)
    }

    override fun resize(width: Int, height: Int) {
        viewWidth = width.coerceAtLeast(1)
        viewHeight = height.coerceAtLeast(1)
    }

    override fun hitTest(normX: Float, normY: Float): HitZone {
        if (normX !in 0.15f..0.85f) return HitZone.NONE
        return when {
            normY in 0.08f..0.46f -> HitZone.HEAD
            normY in 0.46f..0.94f -> HitZone.BODY
            else -> HitZone.NONE
        }
    }

    override fun render(canvas: Canvas, frame: YukiParameterFrame, alpha: Float) {
        val w = viewWidth.toFloat()
        val h = viewHeight.toFloat()
        val cx = w * 0.5f
        val unit = minOf(w, h) * 0.003f

        canvas.save()
        if (!frame.facingRight) {
            canvas.scale(-1f, 1f, cx, h * 0.5f)
        }

        val breathOffset = frame.breath * 3.2f * unit
        val bodyBaseY = h * 0.54f + frame.bodyOffsetY * unit + breathOffset * 0.5f
        val alphaInt = (alpha.coerceIn(0.2f, 1f) * 255).toInt()

        // 1. Back hair (silver-white with physics sway)
        val backHairSway = frame.hairBack * 26f * unit
        fillPaint.shader = LinearGradient(
            cx, h * 0.12f, cx, h * 0.78f,
            Color.argb(alphaInt, 240, 245, 252),
            Color.argb(alphaInt, 198, 214, 232),
            Shader.TileMode.CLAMP
        )
        val backHairPath = Path().apply {
            moveTo(cx - 56f * unit, h * 0.24f)
            quadTo(cx - 88f * unit + backHairSway, h * 0.48f, cx - 72f * unit + backHairSway * 1.3f, h * 0.74f)
            quadTo(cx + backHairSway, h * 0.78f, cx + 72f * unit + backHairSway * 1.3f, h * 0.74f)
            quadTo(cx + 88f * unit + backHairSway, h * 0.48f, cx + 56f * unit, h * 0.24f)
            close()
        }
        canvas.drawPath(backHairPath, fillPaint)
        fillPaint.shader = null

        // 2. Legs & winter boots
        drawLeg(canvas, cx - 22f * unit, bodyBaseY + 62f * unit, frame.legL, unit, alphaInt, frame.isSitting)
        drawLeg(canvas, cx + 22f * unit, bodyBaseY + 62f * unit, frame.legR, unit, alphaInt, frame.isSitting)

        // 3. Arms
        drawArm(canvas, cx - 44f * unit, bodyBaseY - 12f * unit, -frame.armLA - 12f, unit, alphaInt, true)
        drawArm(canvas, cx + 44f * unit, bodyBaseY - 12f * unit, frame.armRA + 12f, unit, alphaInt, false)

        // 4. Winter sweater dress (white & icy-blue)
        canvas.save()
        canvas.rotate(frame.bodyAngleZ * 0.8f, cx, bodyBaseY)
        val skirtSway = frame.skirt * 18f * unit
        fillPaint.shader = LinearGradient(
            cx, bodyBaseY - 26f * unit, cx, bodyBaseY + 76f * unit,
            Color.argb(alphaInt, 250, 252, 255),
            Color.argb(alphaInt, 169, 214, 245),
            Shader.TileMode.CLAMP
        )
        val dressPath = Path().apply {
            moveTo(cx - 38f * unit, bodyBaseY - 22f * unit)
            lineTo(cx + 38f * unit, bodyBaseY - 22f * unit)
            quadTo(cx + 52f * unit + skirtSway * 0.5f, bodyBaseY + 28f * unit, cx + 60f * unit + skirtSway, bodyBaseY + 74f * unit)
            quadTo(cx + skirtSway * 0.5f, bodyBaseY + 80f * unit, cx - 60f * unit + skirtSway, bodyBaseY + 74f * unit)
            quadTo(cx - 52f * unit + skirtSway * 0.5f, bodyBaseY + 28f * unit, cx - 38f * unit, bodyBaseY - 22f * unit)
            close()
        }
        canvas.drawPath(dressPath, fillPaint)
        fillPaint.shader = null

        strokePaint.color = Color.argb(alphaInt, 130, 177, 219)
        strokePaint.strokeWidth = 2.2f * unit
        canvas.drawPath(dressPath, strokePaint)

        // Fur collar & snowflake brooch
        fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
        canvas.drawRoundRect(
            RectF(cx - 34f * unit, bodyBaseY - 30f * unit, cx + 34f * unit, bodyBaseY - 12f * unit),
            12f * unit, 12f * unit, fillPaint
        )
        drawSnowflake(canvas, cx, bodyBaseY - 10f * unit, 8f * unit, alphaInt)
        canvas.restore()

        // 5. Head group (rotates with ParamAngleX/Y/Z)
        val headCx = cx + frame.angleX * 0.5f * unit
        val headCy = h * 0.27f + frame.bodyOffsetY * unit - frame.angleY * 0.35f * unit + breathOffset * 0.35f
        canvas.save()
        canvas.rotate(frame.angleZ, headCx, headCy)

        // Neck
        fillPaint.color = Color.argb(alphaInt, 255, 232, 224)
        canvas.drawRect(headCx - 11f * unit, headCy + 34f * unit, headCx + 11f * unit, bodyBaseY - 16f * unit, fillPaint)

        // Face oval
        fillPaint.color = Color.argb(alphaInt, 255, 239, 233)
        val faceRect = RectF(headCx - 44f * unit, headCy - 46f * unit, headCx + 44f * unit, headCy + 42f * unit)
        canvas.drawOval(faceRect, fillPaint)
        strokePaint.color = Color.argb(alphaInt, 210, 178, 175)
        strokePaint.strokeWidth = 1.6f * unit
        canvas.drawOval(faceRect, strokePaint)

        // Subtle cheek blush
        val blushAlpha = (frame.cheek.coerceIn(0f, 1f) * 140 * (alphaInt / 255f)).toInt()
        fillPaint.color = Color.argb(blushAlpha, 244, 143, 177)
        canvas.drawOval(RectF(headCx - 33f * unit, headCy + 6f * unit, headCx - 16f * unit, headCy + 15f * unit), fillPaint)
        canvas.drawOval(RectF(headCx + 16f * unit, headCy + 6f * unit, headCx + 33f * unit, headCy + 15f * unit), fillPaint)

        // Expressive icy-blue eyes
        drawEye(canvas, headCx - 20f * unit, headCy - 2f * unit, frame.eyeLOpen, frame.eyeLSmile, frame.eyeBallX, frame.eyeBallY, frame.browLY, unit, alphaInt)
        drawEye(canvas, headCx + 20f * unit, headCy - 2f * unit, frame.eyeROpen, frame.eyeRSmile, frame.eyeBallX, frame.eyeBallY, frame.browRY, unit, alphaInt)

        // Delicate nose
        strokePaint.color = Color.argb(alphaInt, 200, 160, 156)
        strokePaint.strokeWidth = 1.5f * unit
        canvas.drawLine(headCx, headCy + 8f * unit, headCx - 1.5f * unit, headCy + 12f * unit, strokePaint)

        // Mouth (form + openY)
        drawMouth(canvas, headCx, headCy + 22f * unit, frame.mouthForm, frame.mouthOpenY, unit, alphaInt)

        // Front bangs & side hair locks with physics
        val frontSway = frame.hairFront * 14f * unit
        val sideSway = frame.hairSide * 18f * unit
        fillPaint.shader = LinearGradient(
            headCx, headCy - 60f * unit, headCx, headCy + 45f * unit,
            Color.argb(alphaInt, 250, 252, 255),
            Color.argb(alphaInt, 212, 224, 240),
            Shader.TileMode.CLAMP
        )
        val bangsPath = Path().apply {
            moveTo(headCx - 50f * unit, headCy - 12f * unit)
            quadTo(headCx - 48f * unit, headCy - 62f * unit, headCx, headCy - 60f * unit)
            quadTo(headCx + 48f * unit, headCy - 62f * unit, headCx + 50f * unit, headCy - 12f * unit)
            lineTo(headCx + 36f * unit + frontSway, headCy - 16f * unit)
            lineTo(headCx + 22f * unit + frontSway, headCy - 3f * unit)
            lineTo(headCx + 8f * unit + frontSway, headCy - 18f * unit)
            lineTo(headCx + frontSway, headCy - 2f * unit)
            lineTo(headCx - 10f * unit + frontSway, headCy - 18f * unit)
            lineTo(headCx - 24f * unit + frontSway, headCy - 4f * unit)
            lineTo(headCx - 38f * unit + frontSway, headCy - 16f * unit)
            close()
        }
        canvas.drawPath(bangsPath, fillPaint)

        // Side locks
        val leftLock = Path().apply {
            moveTo(headCx - 48f * unit, headCy - 18f * unit)
            quadTo(headCx - 58f * unit + sideSway, headCy + 25f * unit, headCx - 42f * unit + sideSway * 1.2f, headCy + 72f * unit)
            quadTo(headCx - 34f * unit + sideSway * 0.5f, headCy + 30f * unit, headCx - 38f * unit, headCy - 10f * unit)
            close()
        }
        val rightLock = Path().apply {
            moveTo(headCx + 48f * unit, headCy - 18f * unit)
            quadTo(headCx + 58f * unit + sideSway, headCy + 25f * unit, headCx + 42f * unit + sideSway * 1.2f, headCy + 72f * unit)
            quadTo(headCx + 34f * unit + sideSway * 0.5f, headCy + 30f * unit, headCx + 38f * unit, headCy - 10f * unit)
            close()
        }
        canvas.drawPath(leftLock, fillPaint)
        canvas.drawPath(rightLock, fillPaint)
        fillPaint.shader = null

        // Snowflake hairpin
        drawSnowflake(canvas, headCx + 32f * unit, headCy - 38f * unit, 9f * unit, alphaInt)

        // Sleeping "Zzz" indicator
        if (frame.isSleeping) {
            fillPaint.color = Color.argb(alphaInt, 66, 165, 245)
            fillPaint.textSize = 16f * unit
            canvas.drawText("Zzz...", headCx + 42f * unit, headCy - 42f * unit, fillPaint)
        }

        canvas.restore()
        canvas.restore()

        // Clear placeholder indicator (never pretends to be final .moc3)
        canvas.drawText("Live2D Placeholder Rig", cx, h - 8f * unit, badgePaint)
    }

    private fun drawEye(
        canvas: Canvas,
        ex: Float,
        ey: Float,
        open: Float,
        smile: Float,
        ballX: Float,
        ballY: Float,
        browY: Float,
        unit: Float,
        alphaInt: Int
    ) {
        // Eyebrow
        strokePaint.color = Color.argb(alphaInt, 144, 164, 174)
        strokePaint.strokeWidth = 2.1f * unit
        val browOffset = -browY * 5f * unit
        canvas.drawLine(ex - 10f * unit, ey - 16f * unit + browOffset, ex + 10f * unit, ey - 17f * unit + browOffset, strokePaint)

        if (open < 0.22f || smile > 0.72f) {
            // Closed / happy curved lash
            strokePaint.color = Color.argb(alphaInt, 55, 71, 79)
            strokePaint.strokeWidth = 2.8f * unit
            val arcRect = RectF(ex - 11f * unit, ey - 5f * unit, ex + 11f * unit, ey + 7f * unit)
            if (smile > 0.72f) {
                canvas.drawArc(arcRect, 200f, 140f, false, strokePaint)
            } else {
                canvas.drawArc(arcRect, 20f, 140f, false, strokePaint)
            }
            return
        }

        val eyeH = 12f * unit * open.coerceIn(0.2f, 1.2f)
        // Sclera
        fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
        canvas.drawOval(RectF(ex - 11f * unit, ey - eyeH, ex + 11f * unit, ey + eyeH), fillPaint)

        // Icy-blue iris
        val ix = ex + ballX * 4f * unit
        val iy = ey - ballY * 3f * unit
        fillPaint.shader = LinearGradient(
            ix, iy - 9f * unit, ix, iy + 9f * unit,
            Color.argb(alphaInt, 21, 101, 192),
            Color.argb(alphaInt, 100, 181, 246),
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(RectF(ix - 7.5f * unit, iy - eyeH * 0.85f, ix + 7.5f * unit, iy + eyeH * 0.85f), fillPaint)
        fillPaint.shader = null

        // Pupil & specular highlight
        fillPaint.color = Color.argb(alphaInt, 13, 38, 76)
        canvas.drawCircle(ix, iy, 3.3f * unit, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
        canvas.drawCircle(ix - 3f * unit, iy - 3.5f * unit, 2.3f * unit, fillPaint)
        canvas.drawCircle(ix + 2.5f * unit, iy + 2.5f * unit, 1.2f * unit, fillPaint)

        // Upper eyelash
        strokePaint.color = Color.argb(alphaInt, 46, 64, 83)
        strokePaint.strokeWidth = 2.8f * unit
        canvas.drawArc(RectF(ex - 12f * unit, ey - eyeH - 1f * unit, ex + 12f * unit, ey + eyeH), 195f, 150f, false, strokePaint)
    }

    private fun drawMouth(canvas: Canvas, mx: Float, my: Float, form: Float, openY: Float, unit: Float, alphaInt: Int) {
        if (openY > 0.14f) {
            fillPaint.color = Color.argb(alphaInt, 229, 115, 115)
            val mh = (4f + openY * 9f) * unit
            canvas.drawOval(RectF(mx - 6.5f * unit, my - mh * 0.4f, mx + 6.5f * unit, my + mh * 0.6f), fillPaint)
        } else {
            strokePaint.color = Color.argb(alphaInt, 160, 100, 100)
            strokePaint.strokeWidth = 2f * unit
            val curve = form * 5f * unit
            val path = Path().apply {
                moveTo(mx - 7f * unit, my)
                quadTo(mx, my + curve, mx + 7f * unit, my)
            }
            canvas.drawPath(path, strokePaint)
        }
    }

    private fun drawArm(canvas: Canvas, ax: Float, ay: Float, angleDeg: Float, unit: Float, alphaInt: Int, isLeft: Boolean) {
        canvas.save()
        canvas.rotate(angleDeg, ax, ay)
        fillPaint.color = Color.argb(alphaInt, 235, 244, 252)
        val dir = if (isLeft) -1f else 1f
        canvas.drawRoundRect(RectF(ax - 9f * unit, ay, ax + 9f * unit, ay + 48f * unit), 9f * unit, 9f * unit, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 255, 239, 233)
        canvas.drawCircle(ax + dir * 1f * unit, ay + 52f * unit, 7f * unit, fillPaint)
        canvas.restore()
    }

    private fun drawLeg(canvas: Canvas, lx: Float, ly: Float, angleDeg: Float, unit: Float, alphaInt: Int, sitting: Boolean) {
        canvas.save()
        val effectiveAngle = if (sitting) angleDeg * 0.5f else angleDeg
        canvas.rotate(effectiveAngle, lx, ly)
        // Dark sheer tights
        fillPaint.color = Color.argb(alphaInt, 62, 68, 84)
        val legLen = if (sitting) 34f * unit else 48f * unit
        canvas.drawRoundRect(RectF(lx - 8.5f * unit, ly, lx + 8.5f * unit, ly + legLen), 7f * unit, 7f * unit, fillPaint)
        // White & icy-blue winter boot
        fillPaint.color = Color.argb(alphaInt, 240, 248, 255)
        canvas.drawRoundRect(RectF(lx - 10f * unit, ly + legLen - 4f * unit, lx + 11f * unit, ly + legLen + 22f * unit), 7f * unit, 7f * unit, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 129, 212, 250)
        canvas.drawRect(lx - 10f * unit, ly + legLen + 14f * unit, lx + 11f * unit, ly + legLen + 22f * unit, fillPaint)
        canvas.restore()
    }

    private fun drawSnowflake(canvas: Canvas, sx: Float, sy: Float, r: Float, alphaInt: Int) {
        strokePaint.color = Color.argb(alphaInt, 79, 195, 247)
        strokePaint.strokeWidth = r * 0.22f
        val d = r * 0.7f
        canvas.drawLine(sx - r, sy, sx + r, sy, strokePaint)
        canvas.drawLine(sx, sy - r, sx, sy + r, strokePaint)
        canvas.drawLine(sx - d, sy - d, sx + d, sy + d, strokePaint)
        canvas.drawLine(sx - d, sy + d, sx + d, sy - d, strokePaint)
    }

    override fun release() {
        // No native resources to free in procedural placeholder
    }
}
