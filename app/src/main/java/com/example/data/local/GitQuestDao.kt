package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GitQuestDao {

    @Query("SELECT * FROM user_stats WHERE id = 0")
    fun getUserStatsFlow(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 0")
    suspend fun getUserStatsDirect(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserStats(stats: UserStatsEntity)

    @Query("SELECT * FROM completed_levels")
    fun getCompletedLevelsFlow(): Flow<List<CompletedLevelEntity>>

    @Query("SELECT * FROM completed_levels")
    suspend fun getCompletedLevelsDirect(): List<CompletedLevelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedLevel(completedLevel: CompletedLevelEntity)

    @Query("SELECT * FROM unlocked_achievements")
    fun getUnlockedAchievementsFlow(): Flow<List<UnlockedAchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlockedAchievement(achievement: UnlockedAchievementEntity)

    @Query("DELETE FROM user_stats")
    suspend fun clearUserStats()

    @Query("DELETE FROM completed_levels")
    suspend fun clearCompletedLevels()

    @Query("DELETE FROM unlocked_achievements")
    suspend fun clearUnlockedAchievements()
}
