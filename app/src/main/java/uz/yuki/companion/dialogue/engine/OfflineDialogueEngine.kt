package uz.yuki.companion.dialogue.engine

import uz.yuki.companion.dialogue.database.UzbekDialogueDatabase
import uz.yuki.companion.dialogue.intents.UzbekIntentDetector
import uz.yuki.companion.personality.mood.EmotionState
import uz.yuki.companion.personality.mood.InteractionEvent
import kotlin.random.Random

/**
 * Completely offline Uzbek dialogue engine with intent detection,
 * mood-weighted response selection, nickname memory, and repeat-prevention cooldowns.
 */
class OfflineDialogueEngine(
    private val random: Random = Random.Default
) {
    private val recentIds = ArrayDeque<String>(10)
    private val maxHistory = 8

    fun respond(
        userInput: String,
        emotion: EmotionState,
        nickname: String
    ): DialogueReply {
        val intent = UzbekIntentDetector.detect(userInput)
        val effectiveName = intent.extractedNickname ?: nickname

        if (intent.extractedNickname != null) {
            return DialogueReply(
                text = "Tanishganimdan xursandman, $effectiveName! Endi ismingizni eslab qolaman.",
                category = DialogueCategory.GREETINGS,
                animation = uz.yuki.companion.character.animation.YukiAnimation.HAPPY_REACTION,
                emotionEvent = InteractionEvent.CHAT_POSITIVE,
                extractedNickname = effectiveName
            )
        }

        val mood = emotion.dominantMood()
        val categoryEntries = UzbekDialogueDatabase.entries.filter { it.category == intent.category }
        val nonRepeated = categoryEntries.filter { it.id !in recentIds }.ifEmpty { categoryEntries }

        val moodMatched = nonRepeated.filter { mood in it.preferredMoods }.ifEmpty { nonRepeated }
        val chosen = moodMatched[random.nextInt(moodMatched.size)]

        recordUsed(chosen.id)

        val finalText = chosen.textUz.replace("{name}", effectiveName)
        val emotionEvent = when {
            intent.isTeasing -> InteractionEvent.CHAT_TEASE
            intent.isPositive -> InteractionEvent.CHAT_POSITIVE
            else -> InteractionEvent.CHAT_NEUTRAL
        }

        return DialogueReply(
            text = finalText,
            category = chosen.category,
            animation = chosen.animation,
            emotionEvent = emotionEvent
        )
    }

    fun quickReaction(category: DialogueCategory, emotion: EmotionState, nickname: String): DialogueReply {
        val mood = emotion.dominantMood()
        val pool = UzbekDialogueDatabase.entries.filter { it.category == category }
        val fresh = pool.filter { it.id !in recentIds }.ifEmpty { pool }
        val moodMatched = fresh.filter { mood in it.preferredMoods }.ifEmpty { fresh }
        val chosen = moodMatched[random.nextInt(moodMatched.size)]
        recordUsed(chosen.id)
        return DialogueReply(
            text = chosen.textUz.replace("{name}", nickname),
            category = chosen.category,
            animation = chosen.animation,
            emotionEvent = InteractionEvent.CHAT_POSITIVE
        )
    }

    private fun recordUsed(id: String) {
        if (recentIds.size >= maxHistory) {
            recentIds.removeFirst()
        }
        recentIds.addLast(id)
    }
}
