package com.example.tq.domain

import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class XPCalculator @Inject constructor() {

    fun calculateQuestXP(
        quest: Quest,
        completedInEstimatedTime: Boolean = false,
        isFirstToday: Boolean = false,
        currentStreak: Int = 0
    ): Int {
        var xp = quest.xpReward.toFloat()

        // Priority multiplier
        xp *= when (quest.priority) {
            Priority.CRITICAL -> 2.0f
            Priority.HIGH -> 1.5f
            Priority.MEDIUM -> 1.0f
            Priority.LOW -> 0.8f
        }

        // Energy difficulty bonus
        if (quest.energyRequired == EnergyLevel.HIGH) {
            xp *= 1.3f
        }

        // Procrastination overcome bonus
        if (quest.timesDeferred > 0) {
            xp += (quest.timesDeferred * 15)
        }

        // Efficiency bonus
        if (completedInEstimatedTime && quest.actualDuration != null && quest.estimatedDuration > 0) {
            val efficiency = quest.actualDuration.toFloat() / quest.estimatedDuration
            if (efficiency <= 1.0f) {
                xp *= 1.2f // Completed on time or early
            }
        }

        // First quest of day bonus
        if (isFirstToday) {
            xp *= 1.15f
        }

        // Streak bonus
        when {
            currentStreak >= 30 -> xp *= 1.5f
            currentStreak >= 14 -> xp *= 1.3f
            currentStreak >= 7 -> xp *= 1.2f
            currentStreak >= 3 -> xp *= 1.1f
        }

        return xp.roundToInt()
    }

    fun calculateHabitXP(
        baseXP: Int,
        habitStreak: Int,
        overallStreak: Int
    ): Int {
        var xp = baseXP.toFloat()

        // Habit streak bonus
        when {
            habitStreak >= 100 -> xp *= 3.0f
            habitStreak >= 50 -> xp *= 2.5f
            habitStreak >= 30 -> xp *= 2.0f
            habitStreak >= 14 -> xp *= 1.5f
            habitStreak >= 7 -> xp *= 1.3f
            habitStreak >= 3 -> xp *= 1.1f
        }

        // Overall streak bonus
        if (overallStreak >= 7) {
            xp *= 1.2f
        }

        return xp.roundToInt()
    }

    fun calculateBonusXPForLevelUp(newLevel: Int): Int {
        // Bonus XP reward for reaching a new level
        return (newLevel * 50)
    }
}
