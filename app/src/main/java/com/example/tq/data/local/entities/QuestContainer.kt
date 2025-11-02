package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Represents a container for quests - named differently per theme:
 * - Hogwarts: Project/Adventure
 * - Middle Earth: Quest/Raid
 * - MCU: Mission/Operation
 * - Professional: Project/Initiative
 */
@Entity(
    tableName = "quest_containers",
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
data class QuestContainer(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String,
    val description: String? = null,
    val icon: String? = null,  // icon identifier
    val color: String? = null,  // custom color override
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val dueDate: Long? = null,
    val active: Boolean = true,
    val totalQuests: Int = 0,
    val completedQuests: Int = 0,
    val totalXPReward: Int = 0,  // sum of all quest XP
    val difficulty: String = "medium",  // easy, medium, hard, legendary
    val tags: String = "[]"  // JSON array
)
