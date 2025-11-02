package com.example.tq.domain

import com.example.tq.data.local.entities.Quest
import com.example.tq.data.local.entities.UserProfile
import javax.inject.Inject
import javax.inject.Singleton

enum class CelebrationType {
    SUBTLE,           // Gentle checkmark, minimal animation
    STANDARD,         // Normal celebration with sound and confetti
    ENTHUSIASTIC,     // Full celebration with lots of effects
    LEVEL_UP,         // Special level up celebration
    STREAK_MILESTONE, // Streak achievement celebration
    OVERCAME_PROCRASTINATION, // Completed after many deferrals
    FIRST_OF_DAY,     // First quest of the day
    CRITICAL_COMPLETE, // Completed a critical priority quest
    STREAK_BROKEN      // Gentle encouragement, not shame
}

data class CelebrationData(
    val type: CelebrationType,
    val title: String,
    val message: String,
    val xpGained: Int,
    val showConfetti: Boolean = true,
    val soundEffect: String? = null,
    val duration: Long = 2000L, // milliseconds
    val additionalRewards: List<String> = emptyList()
)

@Singleton
class CelebrationEngine @Inject constructor() {

    fun determineCelebration(
        quest: Quest,
        userProfile: UserProfile,
        xpGained: Int,
        leveledUp: Boolean = false,
        isFirstToday: Boolean = false,
        newLevel: Int? = null
    ): CelebrationData {
        val userPreference = userProfile.celebrationPreference

        return when {
            leveledUp -> createLevelUpCelebration(xpGained, newLevel ?: userProfile.level, userPreference)

            userProfile.streakCurrent > 0 && userProfile.streakCurrent % 7 == 0 ->
                createStreakMilestoneCelebration(userProfile.streakCurrent, xpGained, userPreference)

            quest.timesDeferred > 3 ->
                createOvercomeProcrastinationCelebration(quest, xpGained, userPreference)

            isFirstToday ->
                createFirstOfDayCelebration(xpGained, userProfile.streakCurrent, userPreference)

            quest.priority == com.example.tq.data.model.Priority.CRITICAL ->
                createCriticalCompleteCelebration(quest, xpGained, userPreference)

            else -> createStandardCelebration(xpGained, userPreference)
        }
    }

    private fun createLevelUpCelebration(xp: Int, newLevel: Int, preference: String): CelebrationData {
        return CelebrationData(
            type = CelebrationType.LEVEL_UP,
            title = "Level Up!",
            message = "You've reached Level $newLevel! Your dedication is inspiring.",
            xpGained = xp,
            showConfetti = preference != "subtle",
            soundEffect = if (preference != "subtle") "level_up" else null,
            duration = if (preference == "enthusiastic") 3000L else 2000L,
            additionalRewards = listOf("New rewards unlocked!")
        )
    }

    private fun createStreakMilestoneCelebration(streak: Int, xp: Int, preference: String): CelebrationData {
        val milestone = when {
            streak >= 100 -> "Legendary"
            streak >= 50 -> "Incredible"
            streak >= 30 -> "Amazing"
            streak >= 14 -> "Impressive"
            else -> "Great"
        }

        return CelebrationData(
            type = CelebrationType.STREAK_MILESTONE,
            title = "$milestone Streak!",
            message = "$streak days in a row! You're building unstoppable momentum.",
            xpGained = xp,
            showConfetti = preference == "enthusiastic",
            soundEffect = if (preference != "subtle") "streak" else null,
            duration = 2500L
        )
    }

    private fun createOvercomeProcrastinationCelebration(quest: Quest, xp: Int, preference: String): CelebrationData {
        return CelebrationData(
            type = CelebrationType.OVERCAME_PROCRASTINATION,
            title = "You Did It!",
            message = "You tackled something you've been putting off. That takes real courage. Extra XP awarded!",
            xpGained = xp,
            showConfetti = preference == "enthusiastic",
            soundEffect = if (preference != "subtle") "overcome" else null,
            duration = 2500L
        )
    }

    private fun createFirstOfDayCelebration(xp: Int, streak: Int, preference: String): CelebrationData {
        return CelebrationData(
            type = CelebrationType.FIRST_OF_DAY,
            title = "Great Start!",
            message = if (streak > 0) "Day $streak of your streak! Keep the momentum going." else "First quest of the day complete!",
            xpGained = xp,
            showConfetti = preference == "enthusiastic",
            soundEffect = if (preference != "subtle") "first_quest" else null,
            duration = 2000L
        )
    }

    private fun createCriticalCompleteCelebration(quest: Quest, xp: Int, preference: String): CelebrationData {
        return CelebrationData(
            type = CelebrationType.CRITICAL_COMPLETE,
            title = "Critical Quest Complete!",
            message = "You conquered a high-priority challenge. Well done!",
            xpGained = xp,
            showConfetti = preference != "subtle",
            soundEffect = if (preference != "subtle") "critical" else null,
            duration = 2000L
        )
    }

    private fun createStandardCelebration(xp: Int, preference: String): CelebrationData {
        val messages = listOf(
            "Quest complete!",
            "Well done!",
            "Another victory!",
            "You're making progress!",
            "Great work!"
        )

        return CelebrationData(
            type = CelebrationType.STANDARD,
            title = messages.random(),
            message = "+$xp XP",
            xpGained = xp,
            showConfetti = preference == "enthusiastic",
            soundEffect = if (preference != "subtle") "complete" else null,
            duration = if (preference == "subtle") 1000L else 1500L
        )
    }

    fun createStreakBrokenEncouragement(): CelebrationData {
        return CelebrationData(
            type = CelebrationType.STREAK_BROKEN,
            title = "It's Okay",
            message = "Every day is a fresh start. You've got this.",
            xpGained = 0,
            showConfetti = false,
            soundEffect = null,
            duration = 2000L
        )
    }
}
