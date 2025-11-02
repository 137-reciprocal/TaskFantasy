package com.example.tq.data.local.dao

import androidx.room.*
import com.example.tq.data.local.entities.Reward
import com.example.tq.data.model.RewardType
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {
    @Query("SELECT * FROM rewards WHERE (userId = :userId OR userId IS NULL) AND unlocked = 1 ORDER BY unlockedAt DESC")
    fun getUnlockedRewards(userId: String): Flow<List<Reward>>

    @Query("SELECT * FROM rewards WHERE (userId = :userId OR userId IS NULL) AND unlocked = 0 AND (unlockLevel IS NULL OR unlockLevel <= :currentLevel) ORDER BY cost ASC")
    fun getAvailableRewards(userId: String, currentLevel: Int): Flow<List<Reward>>

    @Query("SELECT * FROM rewards WHERE (userId = :userId OR userId IS NULL) AND unlocked = 1 AND equipped = 1")
    fun getEquippedRewards(userId: String): Flow<List<Reward>>

    @Query("SELECT * FROM rewards WHERE id = :rewardId")
    fun getRewardById(rewardId: String): Flow<Reward?>

    @Query("SELECT * FROM rewards WHERE (userId = :userId OR userId IS NULL) AND type = :type")
    fun getRewardsByType(userId: String, type: RewardType): Flow<List<Reward>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: Reward)

    @Update
    suspend fun updateReward(reward: Reward)

    @Delete
    suspend fun deleteReward(reward: Reward)

    @Query("UPDATE rewards SET unlocked = 1, unlockedAt = :timestamp WHERE id = :rewardId")
    suspend fun unlockReward(rewardId: String, timestamp: Long)

    @Query("UPDATE rewards SET equipped = 0 WHERE userId = :userId AND type = :type")
    suspend fun unequipAllOfType(userId: String, type: RewardType)

    @Query("UPDATE rewards SET equipped = 1 WHERE id = :rewardId")
    suspend fun equipReward(rewardId: String)

    @Query("SELECT COUNT(*) FROM rewards WHERE (userId = :userId OR userId IS NULL) AND unlocked = 1")
    fun getUnlockedCount(userId: String): Flow<Int>
}
