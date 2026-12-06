package uz.yuki.companion.character.animation

import uz.yuki.companion.character.expressions.YukiExpression

/**
 * All 20 required animations for YUKI.
 */
enum class YukiAnimation(
    val displayNameUz: String,
    val defaultDurationSec: Float,
    val isLooping: Boolean,
    val linkedExpression: YukiExpression? = null
) {
    IDLE("Dam olmoqda", 4.0f, true, YukiExpression.NEUTRAL),
    BREATHING("Nafas olmoqda", 3.6f, true, null),
    BLINKING("Ko'z pirpiratish", 0.28f, false, null),
    LOOKING_AROUND("Atrofga qaramoqda", 3.2f, false, YukiExpression.NEUTRAL),
    WALKING("Yurmoqda", 1.0f, true, YukiExpression.NEUTRAL),
    RUNNING("Yugurmoqda", 0.65f, true, YukiExpression.PLAYFUL),
    SITTING("O'tirmoqda", 6.0f, true, YukiExpression.NEUTRAL),
    SLEEPING("Uxlamoqda", 8.0f, true, YukiExpression.SLEEPY),
    WAVING("Qo'l silkitmoqda", 2.0f, false, YukiExpression.HAPPY),
    JUMPING("Sakramoqda", 0.9f, false, YukiExpression.HAPPY),
    HAPPY_REACTION("Xursand reaksiya", 2.2f, false, YukiExpression.HAPPY),
    ANGRY_REACTION("Jahldor reaksiya", 2.4f, false, YukiExpression.ANGRY),
    SAD_REACTION("Xafa reaksiya", 2.6f, false, YukiExpression.SAD),
    SHY_REACTION("Uyalchan reaksiya", 2.5f, false, YukiExpression.SHY),
    SURPRISED_REACTION("Hayron reaksiya", 1.6f, false, YukiExpression.SURPRISED),
    LAUGHING("Kulmoqda", 2.2f, false, YukiExpression.LAUGHING),
    TOUCH_REACTION("Tegish reaksiyasi", 1.4f, false, YukiExpression.PLAYFUL),
    DRAG_REACTION("Ko'tarish reaksiyasi", 1.0f, true, YukiExpression.SURPRISED),
    PEEKING("Mo'ralamoqda", 3.5f, true, YukiExpression.PLAYFUL),
    RANDOM_PLAYFUL("Sho'x harakat", 2.2f, false, YukiExpression.PLAYFUL)
}
