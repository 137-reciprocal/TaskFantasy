package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.data.model.QuestStatus
import java.util.UUID

@Entity(
    tableName = "quests",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("status"), Index("dueDate")]
)
data class Quest(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val energyRequired: EnergyLevel = EnergyLevel.MEDIUM,
    val estimatedDuration: Int = 30,  // minutes
    val actualDuration: Int? = null,
    val dueDate: Long? = null,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val xpReward: Int = calculateBaseXP(priority, energyRequired),
    val context: String? = null,  // home, work, errand, personal
    val parentQuestId: String? = null,  // for subtasks
    val containerId: String? = null,  // link to project/raid/dungeon
    val timesDeferred: Int = 0,
    val deferHistory: String = "[]",  // JSON array of {timestamp, reason}
    val status: QuestStatus = QuestStatus.ACTIVE,
    val recurrenceRule: String? = null,  // JSON: {frequency, interval, endDate}
    val tags: String = "[]",  // JSON array of tag strings
    val notes: String? = null,
    val startedAt: Long? = null  // when user clicked "start quest"
) {
    companion object {
        fun calculateBaseXP(priority: Priority, energy: EnergyLevel): Int {
            val priorityBase = when (priority) {
                Priority.CRITICAL -> 100
                Priority.HIGH -> 75
                Priority.MEDIUM -> 50
                Priority.LOW -> 30
            }
            val energyMultiplier = when (energy) {
                EnergyLevel.HIGH -> 1.5f
                EnergyLevel.MEDIUM -> 1.0f
                EnergyLevel.LOW -> 0.8f
            }
            return (priorityBase * energyMultiplier).toInt()
        }
    }
}
