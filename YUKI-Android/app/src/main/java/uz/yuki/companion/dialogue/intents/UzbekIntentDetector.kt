package uz.yuki.companion.dialogue.intents

import uz.yuki.companion.dialogue.engine.DialogueCategory

data class DetectedIntent(
    val category: DialogueCategory,
    val extractedNickname: String? = null,
    val isPositive: Boolean = true,
    val isTeasing: Boolean = false
)

object UzbekIntentDetector {

    private val nicknameRegex = Regex(
        pattern = "(?:mening\\s+ismim|ismim|meni\\s+deb\\s+chaqir)\\s+([A-Za-zА-Яа-яЎўҚқҒғҲҳ']{2,20})",
        option = RegexOption.IGNORE_CASE
    )

    private val greetingKeywords = listOf(
        "salom", "assalom", "qalay", "yaxshimisiz", "qandaysan", "salomlar", "hayrli tong", "xayrli kun", "xayrli kech", "hello", "hi"
    )
    private val goodbyeKeywords = listOf(
        "xayr", "ko'rishguncha", "ketdim", "uxladim", "xayrli tun", "bye", "poka"
    )
    private val jokeKeywords = listOf(
        "hazil", "kulgi", "latifa", "qiziq", "kulgili", "kuldir", "joke"
    )
    private val encouragementKeywords = listOf(
        "charchadim", "qiyin", "uddalay olmayapman", "yordam", "dalda", "siqildim", "xafa", "tushkun", "imtihon", "ish ko'p"
    )
    private val questionKeywords = listOf(
        "?", "kim", "nima", "qachon", "qayer", "nega", "qanday", "nechta", "bormi", "bilasanmi"
    )
    private val teasingKeywords = listOf(
        "tentak", "aqlli", "chiroyli", "go'zal", "erkatoy", "uyquchi", "sho'x", "jinni", "shirin"
    )
    private val complaintKeywords = listOf(
        "zerikdim", "yomon", "yoqmayapti", "achchiq", "jahl", "injiq"
    )
    private val dailyKeywords = listOf(
        "ovqat", "choy", "qahva", "ob-havo", "qor", "yomg'ir", "o'qish", "dars", "ish", "bugun", "ertaga"
    )
    private val emotionalKeywords = listOf(
        "yaxshi ko'raman", "sog'indim", "rahmat", "zo'r", "ajoyib", "baxtli", "xursand"
    )

    fun detect(input: String): DetectedIntent {
        val norm = input.trim().lowercase()

        val nameMatch = nicknameRegex.find(input)
        val extractedName = nameMatch?.groupValues?.getOrNull(1)?.replaceFirstChar { it.uppercase() }

        return when {
            greetingKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.GREETINGS, extractedName, isPositive = true)
            goodbyeKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.GOODBYE, extractedName, isPositive = true)
            jokeKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.JOKES, extractedName, isPositive = true)
            encouragementKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.ENCOURAGEMENT, extractedName, isPositive = true)
            emotionalKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.EMOTIONAL_REACTIONS, extractedName, isPositive = true)
            teasingKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.PLAYFUL_TEASING, extractedName, isPositive = false, isTeasing = true)
            complaintKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.COMPLAINTS, extractedName, isPositive = false)
            dailyKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.DAILY_CONVERSATION, extractedName, isPositive = true)
            questionKeywords.any { norm.contains(it) } ->
                DetectedIntent(DialogueCategory.QUESTIONS, extractedName, isPositive = true)
            else ->
                DetectedIntent(DialogueCategory.RANDOM_CHAT, extractedName, isPositive = true)
        }
    }
}
