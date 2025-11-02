package com.example.tq.domain.usecases

import com.example.tq.data.local.entities.Quest
import com.example.tq.data.repository.QuestRepository
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.data.repository.RewardRepository
import com.example.tq.domain.CelebrationData
import com.example.tq.domain.CelebrationEngine
import com.example.tq.domain.XPCalculator
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class CompletionResult(
    val xpGained: Int,
    val leveledUp: Boolean,
    val newLevel: Int?,
    val celebrationData: CelebrationData,
    val unlockedRewards: List<String> = emptyList()
)

class CompleteQuestUseCase @Inject constructor(
    private val questRepository: QuestRepository,
    private val userProgressRepository: UserProgressRepository,
    private val rewardRepository: RewardRepository,
    private val xpCalculator: XPCalculator,
    private val celebrationEngine: CelebrationEngine
) {
    suspend operator fun invoke(
        questId: String,
        userId: String,
        actualDuration: Int? = null
    ): CompletionResult {
        // 1. Get the quest
        val quest = questRepository.getQuestByIdSync(questId)
            ?: throw IllegalArgumentException("Quest not found")

        // 2. Get user profile
        val userProfile = userProgressRepository.getUserProfileSync(userId)
            ?: throw IllegalArgumentException("User profile not found")

        // 3. Check if this is first quest of the day
        val recentlyCompleted = questRepository.getRecentlyCompleted(userId, 1).first()
        val isFirstToday = recentlyCompleted.isEmpty() ||
                !isSameDay(recentlyCompleted.first().completedAt ?: 0L, System.currentTimeMillis())

        // 4. Calculate XP with bonuses
        val completedInTime = actualDuration != null &&
                actualDuration <= quest.estimatedDuration

        val xpGained = xpCalculator.calculateQuestXP(
            quest = quest,
            completedInEstimatedTime = completedInTime,
            isFirstToday = isFirstToday,
            currentStreak = userProfile.streakCurrent
        )

        // 5. Add XP and check for level up
        val levelUpResult = userProgressRepository.addXP(userId, xpGained)

        // 6. Update quest completion status
        questRepository.completeQuest(questId, actualDuration)

        // 7. Increment quest completed count
        userProgressRepository.incrementQuestsCompleted(userId)

        // 8. Update streak if first quest of day
        if (isFirstToday) {
            userProgressRepository.updateStreak(userId)
        }

        // 9. Check for unlocked rewards
        val unlockedRewards = mutableListOf<String>()
        if (levelUpResult.leveledUp) {
            val availableRewards = rewardRepository.getAvailableRewards(userId, levelUpResult.newLevel)
                .first()
                .filter { it.unlockLevel == levelUpResult.newLevel }

            availableRewards.forEach { reward ->
                rewardRepository.unlockReward(reward.id)
                unlockedRewards.add(reward.title)
            }
        }

        // 10. Determine celebration type
        val celebration = celebrationEngine.determineCelebration(
            quest = quest,
            userProfile = userProfile,
            xpGained = xpGained,
            leveledUp = levelUpResult.leveledUp,
            isFirstToday = isFirstToday,
            newLevel = if (levelUpResult.leveledUp) levelUpResult.newLevel else null
        )

        return CompletionResult(
            xpGained = xpGained,
            leveledUp = levelUpResult.leveledUp,
            newLevel = if (levelUpResult.leveledUp) levelUpResult.newLevel else null,
            celebrationData = celebration.copy(additionalRewards = unlockedRewards),
            unlockedRewards = unlockedRewards
        )
    }

    private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = timestamp1 }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = timestamp2 }

        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }
}
