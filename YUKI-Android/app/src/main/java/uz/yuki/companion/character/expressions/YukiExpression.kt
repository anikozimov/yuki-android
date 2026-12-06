package uz.yuki.companion.character.expressions

enum class YukiExpression(
    val displayNameUz: String,
    val eyeOpenTarget: Float,
    val eyeSmileTarget: Float,
    val browYTarget: Float,
    val mouthFormTarget: Float,
    val mouthOpenTarget: Float,
    val cheekTarget: Float
) {
    NEUTRAL("Xotirjam", 1.0f, 0.0f, 0.0f, 0.25f, 0.0f, 0.25f),
    HAPPY("Xursand", 0.95f, 0.75f, 0.35f, 0.9f, 0.1f, 0.55f),
    ANGRY("Jahldor", 0.72f, 0.0f, -0.75f, -0.8f, 0.05f, 0.35f),
    SAD("Xafa", 0.80f, 0.0f, -0.45f, -0.65f, 0.0f, 0.15f),
    SHY("Uyalchan", 0.88f, 0.15f, 0.25f, -0.25f, 0.0f, 1.0f),
    SURPRISED("Hayron", 1.18f, 0.0f, 0.75f, -0.1f, 0.65f, 0.35f),
    LAUGHING("Kulmoqda", 0.15f, 1.0f, 0.45f, 1.0f, 0.75f, 0.7f),
    SLEEPY("Uyqusiragan", 0.22f, 0.0f, -0.2f, -0.1f, 0.12f, 0.2f),
    PLAYFUL("Sho'x", 0.92f, 0.4f, 0.2f, 0.75f, 0.15f, 0.45f)
}
