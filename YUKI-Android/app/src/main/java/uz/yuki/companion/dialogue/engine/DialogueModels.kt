package uz.yuki.companion.dialogue.engine

import uz.yuki.companion.character.animation.YukiAnimation
import uz.yuki.companion.personality.mood.DominantMood
import uz.yuki.companion.personality.mood.InteractionEvent

enum class DialogueCategory(val labelUz: String) {
    GREETINGS("Salomlashish"),
    RANDOM_CHAT("Tasodifiy suhbat"),
    QUESTIONS("Savollar"),
    JOKES("Hazillar"),
    COMPLAINTS("Injiqlik"),
    EMOTIONAL_REACTIONS("Hissiy reaksiya"),
    ENCOURAGEMENT("Dalda berish"),
    DAILY_CONVERSATION("Kundalik suhbat"),
    GOODBYE("Xayrlashuv"),
    PLAYFUL_TEASING("Sho'x hazil")
}

data class DialogueEntry(
    val id: String,
    val category: DialogueCategory,
    val textUz: String,
    val preferredMoods: Set<DominantMood> = emptySet(),
    val animation: YukiAnimation = YukiAnimation.IDLE
)

data class DialogueReply(
    val text: String,
    val category: DialogueCategory,
    val animation: YukiAnimation,
    val emotionEvent: InteractionEvent,
    val extractedNickname: String? = null
)
