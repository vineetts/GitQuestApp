package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.data.models.*
import com.example.data.parser.BundleData
import com.example.data.parser.GitQuestParser
import kotlinx.coroutines.flow.Flow

class GitQuestRepository(
    private val context: Context,
    val dao: GitQuestDao
) {
    // In-memory cache of the game metadata parsed from JSON
    private var cachedBundle: BundleData? = null

    // Load bundle once
    fun getBundle(): BundleData {
        return cachedBundle ?: synchronized(this) {
            val loaded = GitQuestParser.loadAndParseBundle(context) ?: BundleData(emptyList(), emptyMap(), emptyMap())
            cachedBundle = loaded
            loaded
        }
    }

    // --- DB Flow Accessors ---
    val userStats: Flow<UserStatsEntity?> = dao.getUserStatsFlow()
    val completedLevels: Flow<List<CompletedLevelEntity>> = dao.getCompletedLevelsFlow()
    val unlockedAchievements: Flow<List<UnlockedAchievementEntity>> = dao.getUnlockedAchievementsFlow()

    // --- DB Mutators (marked suspend for background safety) ---
    suspend fun saveUserStats(stats: UserStatsEntity) {
        dao.insertOrUpdateUserStats(stats)
    }

    suspend fun getUserStatsDirect(): UserStatsEntity? {
        return dao.getUserStatsDirect()
    }

    suspend fun addCompletedLevel(levelId: String, pathId: String) {
        dao.insertCompletedLevel(CompletedLevelEntity(levelId, pathId))
    }

    suspend fun unlockAchievement(achievementId: String) {
        dao.insertUnlockedAchievement(UnlockedAchievementEntity(achievementId))
    }

    suspend fun resetGameData() {
        dao.clearUserStats()
        dao.clearCompletedLevels()
        dao.clearUnlockedAchievements()
    }
}
