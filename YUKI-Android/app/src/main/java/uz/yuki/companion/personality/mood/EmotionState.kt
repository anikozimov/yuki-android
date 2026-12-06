package uz.yuki.companion.personality.mood

enum class DominantMood(val labelUz: String) {
    HAPPY("Xursand"),
    AFFECTIONATE("Mehribon"),
    PLAYFUL("Sho'x"),
    SHY("Uyalchan"),
    SLEEPY("Uyqusiragan"),
    BORED("Zerikkanga o'xshaydi"),
    GRUMPY("Biroz injiq"),
    NEUTRAL("Xotirjam")
}

data class EmotionState(
    val happiness: Float = 72f,
    val affection: Float = 55f,
    val energy: Float = 80f,
    val boredom: Float = 15f,
    val irritation: Float = 8f
) {
    fun clamped(): EmotionState = copy(
        happiness = happiness.coerceIn(0f, 100f),
        affection = affection.coerceIn(0f, 100f),
        energy = energy.coerceIn(0f, 100f),
        boredom = boredom.coerceIn(0f, 100f),
        irritation = irritation.coerceIn(0f, 100f)
    )

    fun dominantMood(): DominantMood {
        return when {
            energy < 22f -> DominantMood.SLEEPY
            irritation > 65f -> DominantMood.GRUMPY
            boredom > 70f -> DominantMood.BORED
            affection > 75f && happiness > 70f -> DominantMood.AFFECTIONATE
            happiness > 78f -> DominantMood.HAPPY
            happiness > 60f && energy > 60f -> DominantMood.PLAYFUL
            else -> DominantMood.NEUTRAL
        }
    }
}
