package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 0, // Single user stats row
    val name: String,
    val xp: Int,
    val level: Int,
    val currentPathId: String, // "beginner", "intermediate", "expert", "innovator"
    val selectedPersona: String // "school", "uni", "working", "learner"
)

@Entity(tableName = "completed_levels")
data class CompletedLevelEntity(
    @PrimaryKey val levelId: String, // e.g., "b1", "b2", "i1", etc.
    val pathId: String, // e.g. "beginner", "intermediate"
    val dateCompleted: Long = System.currentTimeMillis()
)

@Entity(tableName = "unlocked_achievements")
data class UnlockedAchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
