package com.example.tq.data.repository

import com.example.tq.data.local.dao.UserProfileDao
import com.example.tq.data.local.entities.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

data class LevelUpResult(
    val leveledUp: Boolean,
    val newLevel: Int,
    val xpOverflow: Int
)

@Singleton
class UserProgressRepository @Inject constructor(
    private val userProfileDao: UserProfileDao
) {
    fun getUserProfile(userId: String): Flow<UserProfile?> {
        return userProfileDao.getUserProfile(userId)
    }

    suspend fun getUserProfileSync(userId: String): UserProfile? {
        return userProfileDao.getUserProfileSync(userId)
    }

    suspend fun insertUserProfile(userProfile: UserProfile) {
        userProfileDao.insertUserProfile(userProfile)
    }

    suspend fun updateUserProfile(userProfile: UserProfile) {
        userProfileDao.updateUserProfile(userProfile)
    }

    suspend fun addXP(userId: String, xp: Int): LevelUpResult {
        val profile = userProfileDao.getUserProfileSync(userId) ?: return LevelUpResult(false, 1, 0)

        var currentXP = profile.currentXP + xp
        var level = profile.level
        var xpToNext = profile.xpToNextLevel
        var leveledUp = false

        // Check for level up
        while (currentXP >= xpToNext) {
            currentXP -= xpToNext
            level++
            xpToNext = calculateXPForNextLevel(level)
            leveledUp = true
        }

        userProfileDao.updateLevel(userId, level, currentXP, xpToNext)
        userProfileDao.addXP(userId, xp)

        return LevelUpResult(leveledUp, level, currentXP)
    }

    private fun calculateXPForNextLevel(level: Int): Int {
        // Exponential scaling: each level requires 20% more XP than the previous
        return (100 * Math.pow(1.2, (level - 1).toDouble())).toInt()
    }

    suspend fun updateStreak(userId: String) {
        val profile = userProfileDao.getUserProfileSync(userId) ?: return
        val now = System.currentTimeMillis()
        val lastUpdate = profile.lastStreakUpdate
        val oneDayInMillis = 24 * 60 * 60 * 1000L

        val daysSinceLastUpdate = (now - lastUpdate) / oneDayInMillis

        val newStreak = when {
            daysSinceLastUpdate < 1 -> profile.streakCurrent // Same day
            daysSinceLastUpdate < 2 -> profile.streakCurrent + 1 // Next day - increment
            else -> 1 // Streak broken - reset to 1
        }

        userProfileDao.updateStreak(userId, newStreak, now)
    }

    suspend fun incrementQuestsCompleted(userId: String) {
        userProfileDao.incrementQuestsCompleted(userId)
    }

    suspend fun incrementQuestsDeferred(userId: String) {
        userProfileDao.incrementQuestsDeferred(userId)
    }

    suspend fun recordEmergencyMode(userId: String) {
        userProfileDao.recordEmergencyMode(userId, System.currentTimeMillis())
    }

    suspend fun checkLevelUp(userId: String): Boolean {
        val profile = userProfileDao.getUserProfileSync(userId) ?: return false
        return profile.currentXP >= profile.xpToNextLevel
    }

    suspend fun getCurrentLevel(userId: String): Int {
        return userProfileDao.getUserProfileSync(userId)?.level ?: 1
    }

    suspend fun getCurrentXP(userId: String): Int {
        return userProfileDao.getUserProfileSync(userId)?.currentXP ?: 0
    }

    suspend fun getCurrentStreak(userId: String): Int {
        return userProfileDao.getUserProfileSync(userId)?.streakCurrent ?: 0
    }
}
