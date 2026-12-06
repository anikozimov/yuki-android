package uz.yuki.companion.personality.behavior

import uz.yuki.companion.character.animation.YukiAnimation

enum class BehaviorAction(
    val labelUz: String,
    val animation: YukiAnimation,
    val priority: Int,
    val cooldownMillis: Long,
    val movesAcrossScreen: Boolean = false
) {
    IDLE("Dam olmoqda", YukiAnimation.IDLE, 1, 4_000L),
    LOOK_AROUND("Atrofga qaramoqda", YukiAnimation.LOOKING_AROUND, 2, 12_000L),
    WALK_ACROSS("Ekranda sayr qilmoqda", YukiAnimation.WALKING, 3, 18_000L, movesAcrossScreen = true),
    SIT_DOWN("O'tirib dam olmoqda", YukiAnimation.SITTING, 3, 25_000L),
    SLEEP("Shirin uxlamoqda", YukiAnimation.SLEEPING, 5, 35_000L),
    PEEK_EDGE("Chetdan mo'ralamoqda", YukiAnimation.PEEKING, 3, 28_000L, movesAcrossScreen = true),
    APPROACH_CENTER("Sizga yaqinlashmoqda", YukiAnimation.WALKING, 4, 24_000L, movesAcrossScreen = true),
    PLAYFUL_MOVE("Sho'xlik qilmoqda", YukiAnimation.RANDOM_PLAYFUL, 3, 20_000L),
    WAVE_GREET("Qo'l silkitmoqda", YukiAnimation.WAVING, 4, 30_000L)
}

data class BehaviorDecision(
    val action: BehaviorAction,
    val targetNormX: Float? = null, // 0f..1f when moving horizontally
    val targetNormY: Float? = null
)
