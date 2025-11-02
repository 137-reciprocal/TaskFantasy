package com.example.tq.domain.usecases

import com.example.tq.data.repository.HabitRepository
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.domain.XPCalculator
import javax.inject.Inject

data class HabitCompletionResult(
    val xpGained: Int,
    val newStreak: Int,
    val isNewRecord: Boolean
)

class CompleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val userProgressRepository: UserProgressRepository,
    private val xpCalculator: XPCalculator
) {
    suspend operator fun invoke(
        habitId: String,
        userId: String
    ): HabitCompletionResult {
        // 1. Get habit and complete it (this also updates streak)
        val baseXP = habitRepository.completeHabit(habitId)

        // 2. Get updated habit to check streak
        val updatedHabit = habitRepository.getHabitByIdSync(habitId)
            ?: throw IllegalArgumentException("Habit not found")

        // 3. Get user profile for overall streak
        val userProfile = userProgressRepository.getUserProfileSync(userId)
            ?: throw IllegalArgumentException("User profile not found")

        // 4. Calculate XP with streak bonuses
        val xpGained = xpCalculator.calculateHabitXP(
            baseXP = baseXP,
            habitStreak = updatedHabit.streakCount,
            overallStreak = userProfile.streakCurrent
        )

        // 5. Add XP to user
        userProgressRepository.addXP(userId, xpGained)

        // 6. Check if this is a new record
        val isNewRecord = updatedHabit.streakCount == updatedHabit.longestStreak &&
                updatedHabit.streakCount > 1

        return HabitCompletionResult(
            xpGained = xpGained,
            newStreak = updatedHabit.streakCount,
            isNewRecord = isNewRecord
        )
    }
}
