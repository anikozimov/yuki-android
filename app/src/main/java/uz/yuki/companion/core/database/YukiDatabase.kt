package uz.yuki.companion.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConversationMessageEntity::class,
        UserMemoryFactEntity::class,
        EmotionSnapshotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class YukiDatabase : RoomDatabase() {
    abstract fun yukiDao(): YukiDao

    companion object {
        @Volatile
        private var INSTANCE: YukiDatabase? = null

        fun getInstance(context: Context): YukiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YukiDatabase::class.java,
                    "yuki_companion.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
