package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tq.data.model.RewardType
import java.util.UUID

@Entity(
    tableName = "rewards",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("unlocked")]
)
data class Reward(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String? = null,  // null = system reward available to all
    val title: String,
    val description: String,
    val cost: Int = 0,  // in XP or special currency
    val type: RewardType,
    val themeSpecific: String = "{}",  // JSON: {theme: assetPath/configData}
    val unlocked: Boolean = false,
    val equipped: Boolean = false,
    val unlockLevel: Int? = null,  // level requirement
    val unlockQuestCount: Int? = null,  // quest completion requirement
    val unlockedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val category: String? = null,  // avatar, background, theme, power-up
    val duration: Int? = null,  // for temporary rewards (in days)
    val expiresAt: Long? = null,
    val isSystem: Boolean = true  // true for built-in rewards
)
