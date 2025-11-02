package com.example.tq.data.repository

import com.example.tq.data.local.dao.RewardDao
import com.example.tq.data.local.entities.Reward
import com.example.tq.data.model.RewardType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RewardRepository @Inject constructor(
    private val rewardDao: RewardDao
) {
    fun getUnlockedRewards(userId: String): Flow<List<Reward>> {
        return rewardDao.getUnlockedRewards(userId)
    }

    fun getAvailableRewards(userId: String, currentLevel: Int): Flow<List<Reward>> {
        return rewardDao.getAvailableRewards(userId, currentLevel)
    }

    fun getEquippedRewards(userId: String): Flow<List<Reward>> {
        return rewardDao.getEquippedRewards(userId)
    }

    fun getRewardById(rewardId: String): Flow<Reward?> {
        return rewardDao.getRewardById(rewardId)
    }

    fun getRewardsByType(userId: String, type: RewardType): Flow<List<Reward>> {
        return rewardDao.getRewardsByType(userId, type)
    }

    suspend fun insertReward(reward: Reward) {
        rewardDao.insertReward(reward)
    }

    suspend fun updateReward(reward: Reward) {
        rewardDao.updateReward(reward)
    }

    suspend fun deleteReward(reward: Reward) {
        rewardDao.deleteReward(reward)
    }

    suspend fun unlockReward(rewardId: String) {
        rewardDao.unlockReward(rewardId, System.currentTimeMillis())
    }

    suspend fun equipReward(userId: String, rewardId: String, rewardType: RewardType) {
        // Unequip all rewards of the same type
        rewardDao.unequipAllOfType(userId, rewardType)
        // Equip the selected reward
        rewardDao.equipReward(rewardId)
    }

    suspend fun unequipReward(reward: Reward) {
        rewardDao.updateReward(reward.copy(equipped = false))
    }

    fun getUnlockedCount(userId: String): Flow<Int> {
        return rewardDao.getUnlockedCount(userId)
    }

    suspend fun initializeSystemRewards(userId: String) {
        // This would be called once to populate default rewards
        val systemRewards = createDefaultRewards()
        systemRewards.forEach { reward ->
            rewardDao.insertReward(reward)
        }
    }

    private fun createDefaultRewards(): List<Reward> {
        return listOf(
            // Cosmetic rewards
            Reward(
                title = "Golden Snitch Avatar",
                description = "Show off your Seeker skills with this exclusive avatar",
                cost = 500,
                type = RewardType.COSMETIC,
                category = "avatar",
                unlockLevel = 5
            ),
            Reward(
                title = "Shire Background",
                description = "A peaceful hobbit hole backdrop",
                cost = 300,
                type = RewardType.COSMETIC,
                category = "background",
                unlockLevel = 3
            ),
            // Functional rewards
            Reward(
                title = "Quest Skip Token",
                description = "Skip one low-priority quest without penalty",
                cost = 200,
                type = RewardType.FUNCTIONAL,
                category = "power-up",
                unlockLevel = 2
            ),
            Reward(
                title = "XP Boost (24h)",
                description = "Earn 50% more XP for 24 hours",
                cost = 400,
                type = RewardType.FUNCTIONAL,
                category = "power-up",
                unlockLevel = 4,
                duration = 1
            )
        )
    }
}
