package uz.yuki.companion.memory.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import uz.yuki.companion.core.common.TimeProvider
import uz.yuki.companion.core.database.ConversationMessageEntity
import uz.yuki.companion.core.database.EmotionSnapshotEntity
import uz.yuki.companion.core.database.UserMemoryFactEntity
import uz.yuki.companion.core.database.YukiDao
import uz.yuki.companion.core.preferences.UserSettings
import uz.yuki.companion.core.preferences.YukiPreferencesDataStore

class MemoryRepository(
    private val dao: YukiDao,
    private val preferences: YukiPreferencesDataStore,
    private val timeProvider: TimeProvider
) {
    val messagesFlow: Flow<List<ConversationMessageEntity>> = dao.observeMessages()
    val memoryFactsFlow: Flow<List<UserMemoryFactEntity>> = dao.observeMemoryFacts()
    val emotionSnapshotFlow: Flow<EmotionSnapshotEntity?> = dao.observeEmotionSnapshot()
    val settingsFlow: Flow<UserSettings> = preferences.settingsFlow

    suspend fun recordMessage(
        sender: String,
        text: String,
        intentTag: String,
        moodSnapshot: String
    ) {
        dao.insertMessage(
            ConversationMessageEntity(
                sender = sender,
                text = text,
                intentTag = intentTag,
                moodSnapshot = moodSnapshot,
                timestampMillis = timeProvider.nowMillis()
            )
        )
    }

    suspend fun getRecentMessages(limit: Int = 12): List<ConversationMessageEntity> {
        return dao.getRecentMessages(limit).reversed()
    }

    suspend fun deleteMessage(id: Long) = dao.deleteMessageById(id)

    suspend fun clearConversationHistory() = dao.clearAllMessages()

    suspend fun saveUserNickname(nickname: String) {
        val clean = nickname.trim().ifEmpty { "Do'stim" }
        preferences.setNickname(clean)
        dao.upsertMemoryFact(
            UserMemoryFactEntity(
                key = "nickname",
                value = clean,
                category = "NICKNAME",
                updatedAtMillis = timeProvider.nowMillis()
            )
        )
    }

    suspend fun saveMemoryFact(key: String, value: String, category: String = "PREFERENCE") {
        val existing = dao.getMemoryFactByKey(key)
        dao.upsertMemoryFact(
            UserMemoryFactEntity(
                id = existing?.id ?: 0,
                key = key.trim(),
                value = value.trim(),
                category = category,
                updatedAtMillis = timeProvider.nowMillis()
            )
        )
    }

    suspend fun deleteMemoryFact(id: Long) = dao.deleteMemoryFactById(id)

    suspend fun clearAllMemories() {
        dao.clearAllMemoryFacts()
        dao.clearAllMessages()
    }

    suspend fun getNickname(): String {
        return preferences.settingsFlow.first().userNickname
    }

    suspend fun saveEmotionSnapshot(
        happiness: Float,
        affection: Float,
        energy: Float,
        boredom: Float,
        irritation: Float
    ) {
        dao.upsertEmotionSnapshot(
            EmotionSnapshotEntity(
                id = 1,
                happiness = happiness,
                affection = affection,
                energy = energy,
                boredom = boredom,
                irritation = irritation,
                lastInteractionMillis = timeProvider.nowMillis()
            )
        )
    }

    suspend fun loadEmotionSnapshot(): EmotionSnapshotEntity? = dao.getEmotionSnapshot()
}
