package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_profile",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class UserProfile(
    @PrimaryKey
    val userId: String,
    val level: Int = 1,
    val totalXP: Int = 0,
    val currentXP: Int = 0,
    val xpToNextLevel: Int = 100,
    val energyPattern: String = "{}",  // JSON: {hour: avgEnergyLevel}
    val streakCurrent: Int = 0,
    val streakLongest: Int = 0,
    val lastActive: Long = System.currentTimeMillis(),
    val lastStreakUpdate: Long = System.currentTimeMillis(),
    val emergencyModeCount: Int = 0,
    val lastEmergencyMode: Long? = null,
    val totalQuestsCompleted: Int = 0,
    val totalQuestsDeferred: Int = 0,
    val averageQuestCompletionTime: Float = 0f,  // minutes
    val celebrationPreference: String = "standard"  // subtle, standard, enthusiastic
)
