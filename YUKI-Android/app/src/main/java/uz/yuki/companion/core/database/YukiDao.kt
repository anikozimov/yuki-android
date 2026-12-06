package uz.yuki.companion.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface YukiDao {

    @Query("SELECT * FROM conversation_messages ORDER BY timestampMillis ASC")
    fun observeMessages(): Flow<List<ConversationMessageEntity>>

    @Query("SELECT * FROM conversation_messages ORDER BY timestampMillis DESC LIMIT :limit")
    suspend fun getRecentMessages(limit: Int): List<ConversationMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ConversationMessageEntity): Long

    @Query("DELETE FROM conversation_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)

    @Query("DELETE FROM conversation_messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM user_preferences_memory ORDER BY updatedAtMillis DESC")
    fun observeMemoryFacts(): Flow<List<UserMemoryFactEntity>>

    @Query("SELECT * FROM user_preferences_memory WHERE `key` = :key LIMIT 1")
    suspend fun getMemoryFactByKey(key: String): UserMemoryFactEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryFact(fact: UserMemoryFactEntity): Long

    @Query("DELETE FROM user_preferences_memory WHERE id = :id")
    suspend fun deleteMemoryFactById(id: Long)

    @Query("DELETE FROM user_preferences_memory WHERE `key` = :key")
    suspend fun deleteMemoryFactByKey(key: String)

    @Query("DELETE FROM user_preferences_memory")
    suspend fun clearAllMemoryFacts()

    @Query("SELECT * FROM emotion_state WHERE id = 1")
    fun observeEmotionSnapshot(): Flow<EmotionSnapshotEntity?>

    @Query("SELECT * FROM emotion_state WHERE id = 1")
    suspend fun getEmotionSnapshot(): EmotionSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEmotionSnapshot(snapshot: EmotionSnapshotEntity)
}
