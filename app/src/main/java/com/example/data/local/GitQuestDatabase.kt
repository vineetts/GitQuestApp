package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserStatsEntity::class,
        CompletedLevelEntity::class,
        UnlockedAchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GitQuestDatabase : RoomDatabase() {

    abstract fun gitQuestDao(): GitQuestDao

    companion object {
        @Volatile
        private var INSTANCE: GitQuestDatabase? = null

        fun getDatabase(context: Context): GitQuestDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GitQuestDatabase::class.java,
                    "git_quest_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
