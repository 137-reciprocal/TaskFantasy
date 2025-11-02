package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.TimeOfDay
import java.util.UUID

@Entity(
    tableName = "daily_habits",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("active")]
)
data class DailyHabit(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String? = null,
    val energyRequired: EnergyLevel = EnergyLevel.LOW,
    val timeOfDay: TimeOfDay = TimeOfDay.ANY,
    val xpReward: Int = 25,
    val streakCount: Int = 0,
    val longestStreak: Int = 0,
    val completedDates: String = "[]",  // JSON array of timestamps
    val skipDates: String = "[]",  // JSON array of {timestamp, reason}
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderTime: Long? = null,  // time of day in milliseconds from midnight
    val icon: String? = null,  // icon identifier
    val color: String? = null  // hex color for visual distinction
)
