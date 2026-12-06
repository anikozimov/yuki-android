package uz.yuki.companion.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_messages")
data class ConversationMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "USER" or "YUKI"
    val text: String,
    val intentTag: String,
    val moodSnapshot: String,
    val timestampMillis: Long
)

@Entity(tableName = "user_preferences_memory")
data class UserMemoryFactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val key: String,
    val value: String,
    val category: String, // "NICKNAME", "PREFERENCE", "CONTEXT"
    val updatedAtMillis: Long
)

@Entity(tableName = "emotion_state")
data class EmotionSnapshotEntity(
    @PrimaryKey val id: Int = 1,
    val happiness: Float,
    val affection: Float,
    val energy: Float,
    val boredom: Float,
    val irritation: Float,
    val lastInteractionMillis: Long
)
