package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tq.data.model.MoodOption
import java.util.UUID

@Entity(
    tableName = "emergency_support_log",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("triggeredAt")]
)
data class EmergencySupportLog(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val triggeredAt: Long = System.currentTimeMillis(),
    val triggerReason: String? = null,  // user_initiated, automatic, etc.
    val moodSelected: MoodOption? = null,
    val actionsTaken: String = "[]",  // JSON array of action strings
    val durationMinutes: Int = 0,
    val questsDeferred: Int = 0,
    val exitedAt: Long? = null,
    val helpfulnessRating: Int? = null,  // 1-5 rating after exit
    val notes: String? = null,
    val breathingExerciseCompleted: Boolean = false,
    val emergencyContactNotified: Boolean = false
)
