package uz.yuki.companion.character.animation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.yuki.companion.character.expressions.YukiExpression
import uz.yuki.companion.character.live2d.YukiParameterFrame
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * Parameter-based Live2D animation & physics controller.
 * Smoothly interpolates between all 20 animations, natural blinking,
 * breathing, expression transitions, and spring physics for hair and outfit.
 */
class YukiAnimationController {

    private val _currentAnimation = MutableStateFlow(YukiAnimation.IDLE)
    val currentAnimation: StateFlow<YukiAnimation> = _currentAnimation.asStateFlow()

    private val _currentExpression = MutableStateFlow(YukiExpression.NEUTRAL)
    val currentExpression: StateFlow<YukiExpression> = _currentExpression.asStateFlow()

    private val _frame = MutableStateFlow(YukiParameterFrame())
    val frame: StateFlow<YukiParameterFrame> = _frame.asStateFlow()

    private var elapsedSec = 0f
    private var animTimeSec = 0f
    private var animDurationSec = YukiAnimation.IDLE.defaultDurationSec
    private var facingRight = true

    // Natural blink timer
    private var blinkCooldownSec = 3.2f
    private var blinkProgress = -1f

    // Hair & skirt spring physics state
    private var hairFrontVel = 0f
    private var hairSideVel = 0f
    private var hairBackVel = 0f
    private var skirtVel = 0f

    // Drag velocity influence
    private var dragTiltX = 0f
    private var dragTiltY = 0f

    // Lip-sync override when TTS speaks
    private var lipSyncLevel = 0f

    fun playAnimation(animation: YukiAnimation, expressionOverride: YukiExpression? = null) {
        _currentAnimation.value = animation
        animTimeSec = 0f
        animDurationSec = animation.defaultDurationSec
        val targetExpr = expressionOverride ?: animation.linkedExpression
        if (targetExpr != null) {
            _currentExpression.value = targetExpr
        }
    }

    fun setExpression(expression: YukiExpression) {
        _currentExpression.value = expression
    }

    fun setFacingRight(right: Boolean) {
        facingRight = right
    }

    fun setDragVelocity(vx: Float, vy: Float) {
        dragTiltX = (vx * 0.04f).coerceIn(-18f, 18f)
        dragTiltY = (vy * 0.03f).coerceIn(-12f, 12f)
    }

    fun setLipSyncLevel(level: Float) {
        lipSyncLevel = level.coerceIn(0f, 1f)
    }

    fun step(dtSec: Float) {
        val dt = dtSec.coerceIn(0.001f, 0.1f)
        elapsedSec += dt
        animTimeSec += dt

        val anim = _currentAnimation.value
        if (!anim.isLooping && animTimeSec >= animDurationSec) {
            // Return smoothly to IDLE
            _currentAnimation.value = YukiAnimation.IDLE
            _currentExpression.value = YukiExpression.NEUTRAL
            animTimeSec = 0f
            animDurationSec = YukiAnimation.IDLE.defaultDurationSec
        }

        // 1. Continuous breathing sine wave
        val breath = (sin(elapsedSec * (2f * PI.toFloat() / 3.6f)) * 0.5f + 0.5f)

        // 2. Natural randomized blinking (suppressed when sleeping or laughing)
        var blinkFactor = 1f
        if (anim != YukiAnimation.SLEEPING && anim != YukiAnimation.LAUGHING) {
            if (anim == YukiAnimation.BLINKING) {
                blinkFactor = computeBlinkCurve((animTimeSec / animDurationSec).coerceIn(0f, 1f))
            } else {
                blinkCooldownSec -= dt
                if (blinkCooldownSec <= 0f) {
                    blinkProgress = 0f
                    blinkCooldownSec = Random.nextFloat() * 3.5f + 2.2f
                }
                if (blinkProgress >= 0f) {
                    blinkProgress += dt / 0.24f
                    if (blinkProgress >= 1f) {
                        blinkProgress = -1f
                    } else {
                        blinkFactor = computeBlinkCurve(blinkProgress)
                    }
                }
            }
        }

        // 3. Target pose parameters from active animation
        var targetAngleX = sin(elapsedSec * 0.7f) * 3.5f
        var targetAngleY = sin(elapsedSec * 0.5f) * 2.0f
        var targetAngleZ = sin(elapsedSec * 0.6f) * 2.0f
        var targetEyeBallX = 0f
        var targetEyeBallY = 0f
        var targetBodyX = sin(elapsedSec * 0.6f) * 1.2f
        var targetBodyY = 0f
        var targetBodyZ = sin(elapsedSec * 0.5f) * 1.0f
        var targetArmL = 0f
        var targetArmR = 0f
        var targetLegL = 0f
        var targetLegR = 0f
        var targetOffsetY = 0f
        var isSitting = false
        var isSleeping = false
        var isPeeking = false

        when (anim) {
            YukiAnimation.IDLE, YukiAnimation.BREATHING, YukiAnimation.BLINKING -> {
                targetArmL = sin(elapsedSec * 1.1f) * 2.5f
                targetArmR = -sin(elapsedSec * 1.1f) * 2.5f
            }
            YukiAnimation.LOOKING_AROUND -> {
                val p = sin(animTimeSec * 2.2f)
                targetAngleX = p * 18f
                targetEyeBallX = p * 0.8f
                targetEyeBallY = sin(animTimeSec * 1.5f) * 0.25f
                targetAngleZ = p * 5f
            }
            YukiAnimation.WALKING -> {
                val cycle = animTimeSec * (2f * PI.toFloat() / 0.85f)
                targetLegL = sin(cycle) * 20f
                targetLegR = -sin(cycle) * 20f
                targetArmL = -sin(cycle) * 16f
                targetArmR = sin(cycle) * 16f
                targetBodyX = if (facingRight) 4f else -4f
                targetOffsetY = abs(sin(cycle)) * -6f
                targetAngleZ = sin(cycle) * 3f
            }
            YukiAnimation.RUNNING -> {
                val cycle = animTimeSec * (2f * PI.toFloat() / 0.5f)
                targetLegL = sin(cycle) * 28f
                targetLegR = -sin(cycle) * 28f
                targetArmL = -sin(cycle) * 26f
                targetArmR = sin(cycle) * 26f
                targetBodyX = if (facingRight) 8f else -8f
                targetOffsetY = abs(sin(cycle)) * -11f
                targetAngleY = -5f
            }
            YukiAnimation.SITTING -> {
                isSitting = true
                targetOffsetY = 18f
                targetBodyY = -4f
                targetAngleZ = sin(elapsedSec * 0.8f) * 3f
                targetLegL = 12f
                targetLegR = -12f
            }
            YukiAnimation.SLEEPING -> {
                isSleeping = true
                targetOffsetY = 16f
                targetAngleY = -12f
                targetAngleZ = 10f + sin(elapsedSec * 0.8f) * 2f
                targetBodyY = -5f
            }
            YukiAnimation.WAVING -> {
                val wave = sin(animTimeSec * 10f) * 16f
                targetArmR = 38f + wave
                targetAngleZ = -6f
                targetAngleX = 6f
            }
            YukiAnimation.JUMPING -> {
                val t = (animTimeSec / animDurationSec).coerceIn(0f, 1f)
                val arc = sin(t * PI.toFloat())
                targetOffsetY = -arc * 38f
                targetArmL = arc * 32f
                targetArmR = arc * 32f
                targetBodyY = arc * 6f
            }
            YukiAnimation.HAPPY_REACTION -> {
                val bounce = abs(sin(animTimeSec * 6f))
                targetOffsetY = -bounce * 10f
                targetAngleZ = sin(animTimeSec * 5f) * 8f
                targetArmL = 18f
                targetArmR = 18f
            }
            YukiAnimation.ANGRY_REACTION -> {
                targetAngleX = -8f
                targetAngleY = -6f
                targetBodyZ = sin(animTimeSec * 14f) * 2.5f
                targetArmL = -10f
                targetArmR = -10f
            }
            YukiAnimation.SAD_REACTION -> {
                targetAngleY = -14f
                targetAngleZ = -5f
                targetEyeBallY = -0.4f
                targetBodyY = -4f
            }
            YukiAnimation.SHY_REACTION -> {
                targetAngleX = 12f
                targetAngleY = -8f
                targetAngleZ = 8f
                targetEyeBallX = -0.5f
                targetArmL = 14f
                targetArmR = 14f
            }
            YukiAnimation.SURPRISED_REACTION -> {
                val jolt = sin((animTimeSec / animDurationSec).coerceIn(0f, 1f) * PI.toFloat())
                targetOffsetY = -jolt * 14f
                targetAngleY = 8f
                targetArmL = 24f
                targetArmR = 24f
            }
            YukiAnimation.LAUGHING -> {
                val chuckle = sin(animTimeSec * 12f)
                targetOffsetY = -abs(chuckle) * 6f
                targetAngleZ = chuckle * 5f
                targetArmL = 14f
                targetArmR = 14f
            }
            YukiAnimation.TOUCH_REACTION -> {
                targetAngleZ = sin(animTimeSec * 8f) * 9f
                targetAngleX = 8f
                targetArmR = 20f
            }
            YukiAnimation.DRAG_REACTION -> {
                targetAngleX = dragTiltX
                targetAngleY = dragTiltY
                targetAngleZ = -dragTiltX * 0.6f
                targetBodyX = dragTiltX * 0.45f
                targetLegL = -dragTiltX * 0.9f
                targetLegR = -dragTiltX * 0.7f
                targetArmL = 22f
                targetArmR = 22f
            }
            YukiAnimation.PEEKING -> {
                isPeeking = true
                targetAngleX = if (facingRight) 16f else -16f
                targetAngleZ = if (facingRight) 10f else -10f
                targetEyeBallX = if (facingRight) 0.5f else -0.5f
            }
            YukiAnimation.RANDOM_PLAYFUL -> {
                targetAngleZ = sin(animTimeSec * 4.5f) * 12f
                targetArmL = sin(animTimeSec * 5f) * 22f
                targetArmR = -sin(animTimeSec * 5f) * 22f
                targetOffsetY = -abs(sin(animTimeSec * 4f)) * 8f
            }
        }

        // 4. Expression parameter targets
        val expr = _currentExpression.value
        val targetEyeOpen = (expr.eyeOpenTarget * blinkFactor).coerceIn(0f, 1.2f)
        val targetMouthOpen = maxOf(expr.mouthOpenTarget, lipSyncLevel)

        // 5. Exponential smooth damping
        val prev = _frame.value
        val smooth = (1f - kotlin.math.exp(-12f * dt)).coerceIn(0.05f, 1f)
        val newAngleX = lerp(prev.angleX, targetAngleX, smooth)
        val newAngleZ = lerp(prev.angleZ, targetAngleZ, smooth)
        val newBodyX = lerp(prev.bodyAngleX, targetBodyX, smooth)

        // 6. Spring-damper physics for hair & skirt
        val hairTarget = -(newAngleX * 0.025f + newAngleZ * 0.03f + newBodyX * 0.04f)
        val (hf, hfv) = stepSpring(prev.hairFront, hairFrontVel, hairTarget * 0.8f, 95f, 9f, dt)
        val (hs, hsv) = stepSpring(prev.hairSide, hairSideVel, hairTarget * 1.1f, 80f, 8f, dt)
        val (hb, hbv) = stepSpring(prev.hairBack, hairBackVel, hairTarget * 1.3f, 65f, 7f, dt)
        val (sk, skv) = stepSpring(prev.skirt, skirtVel, -newBodyX * 0.06f, 85f, 8.5f, dt)
        hairFrontVel = hfv
        hairSideVel = hsv
        hairBackVel = hbv
        skirtVel = skv

        _frame.value = YukiParameterFrame(
            angleX = newAngleX,
            angleY = lerp(prev.angleY, targetAngleY, smooth),
            angleZ = newAngleZ,
            eyeLOpen = lerp(prev.eyeLOpen, targetEyeOpen, 0.45f),
            eyeROpen = lerp(prev.eyeROpen, targetEyeOpen, 0.45f),
            eyeLSmile = lerp(prev.eyeLSmile, expr.eyeSmileTarget, smooth),
            eyeRSmile = lerp(prev.eyeRSmile, expr.eyeSmileTarget, smooth),
            eyeBallX = lerp(prev.eyeBallX, targetEyeBallX, smooth),
            eyeBallY = lerp(prev.eyeBallY, targetEyeBallY, smooth),
            browLY = lerp(prev.browLY, expr.browYTarget, smooth),
            browRY = lerp(prev.browRY, expr.browYTarget, smooth),
            mouthForm = lerp(prev.mouthForm, expr.mouthFormTarget, smooth),
            mouthOpenY = lerp(prev.mouthOpenY, targetMouthOpen, 0.4f),
            cheek = lerp(prev.cheek, expr.cheekTarget, smooth),
            breath = breath,
            hairFront = hf.coerceIn(-1f, 1f),
            hairSide = hs.coerceIn(-1f, 1f),
            hairBack = hb.coerceIn(-1f, 1f),
            bodyAngleX = newBodyX,
            bodyAngleY = lerp(prev.bodyAngleY, targetBodyY, smooth),
            bodyAngleZ = lerp(prev.bodyAngleZ, targetBodyZ, smooth),
            armLA = lerp(prev.armLA, targetArmL, smooth),
            armRA = lerp(prev.armRA, targetArmR, smooth),
            legL = lerp(prev.legL, targetLegL, smooth),
            legR = lerp(prev.legR, targetLegR, smooth),
            skirt = sk.coerceIn(-1f, 1f),
            bodyOffsetY = lerp(prev.bodyOffsetY, targetOffsetY, smooth),
            facingRight = facingRight,
            isSitting = isSitting,
            isSleeping = isSleeping,
            isPeeking = isPeeking
        )
    }

    private fun computeBlinkCurve(t: Float): Float {
        // 0 -> 0.5 closes eye, 0.5 -> 1.0 opens eye
        return if (t < 0.5f) {
            1f - (t * 2f)
        } else {
            (t - 0.5f) * 2f
        }.coerceIn(0f, 1f)
    }

    private fun stepSpring(
        value: Float,
        velocity: Float,
        target: Float,
        stiffness: Float,
        damping: Float,
        dt: Float
    ): Pair<Float, Float> {
        val force = (target - value) * stiffness
        val newVel = (velocity + force * dt) * kotlin.math.exp(-damping * dt)
        val newVal = value + newVel * dt
        return newVal to newVel
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
