package com.example.tq.data.local.dao

import androidx.room.*
import com.example.tq.data.local.entities.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE userId = :userId")
    fun getUserProfile(userId: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE userId = :userId")
    suspend fun getUserProfileSync(userId: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)

    @Update
    suspend fun updateUserProfile(userProfile: UserProfile)

    @Query("UPDATE user_profile SET totalXP = totalXP + :xp, currentXP = currentXP + :xp WHERE userId = :userId")
    suspend fun addXP(userId: String, xp: Int)

    @Query("UPDATE user_profile SET level = :newLevel, currentXP = :newCurrentXP, xpToNextLevel = :newXpToNext WHERE userId = :userId")
    suspend fun updateLevel(userId: String, newLevel: Int, newCurrentXP: Int, newXpToNext: Int)

    @Query("UPDATE user_profile SET streakCurrent = :streak, streakLongest = CASE WHEN :streak > streakLongest THEN :streak ELSE streakLongest END, lastStreakUpdate = :timestamp WHERE userId = :userId")
    suspend fun updateStreak(userId: String, streak: Int, timestamp: Long)

    @Query("UPDATE user_profile SET totalQuestsCompleted = totalQuestsCompleted + 1 WHERE userId = :userId")
    suspend fun incrementQuestsCompleted(userId: String)

    @Query("UPDATE user_profile SET totalQuestsDeferred = totalQuestsDeferred + 1 WHERE userId = :userId")
    suspend fun incrementQuestsDeferred(userId: String)

    @Query("UPDATE user_profile SET emergencyModeCount = emergencyModeCount + 1, lastEmergencyMode = :timestamp WHERE userId = :userId")
    suspend fun recordEmergencyMode(userId: String, timestamp: Long)
}
