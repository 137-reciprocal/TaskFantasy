package com.example.tq.data.repository

import com.example.tq.data.local.dao.DailyHabitDao
import com.example.tq.data.local.entities.DailyHabit
import com.example.tq.data.model.TimeOfDay
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val dailyHabitDao: DailyHabitDao
) {
    private val gson = Gson()

    fun getActiveHabits(userId: String): Flow<List<DailyHabit>> {
        return dailyHabitDao.getActiveHabits(userId)
    }

    fun getHabitsByTimeOfDay(userId: String, timeOfDay: TimeOfDay): Flow<List<DailyHabit>> {
        return dailyHabitDao.getHabitsByTimeOfDay(userId, timeOfDay)
    }

    fun getHabitById(habitId: String): Flow<DailyHabit?> {
        return dailyHabitDao.getHabitById(habitId)
    }

    suspend fun getHabitByIdSync(habitId: String): DailyHabit? {
        return dailyHabitDao.getHabitByIdSync(habitId)
    }

    suspend fun insertHabit(habit: DailyHabit) {
        dailyHabitDao.insertHabit(habit)
    }

    suspend fun updateHabit(habit: DailyHabit) {
        dailyHabitDao.updateHabit(habit)
    }

    suspend fun deleteHabit(habit: DailyHabit) {
        dailyHabitDao.deleteHabit(habit)
    }

    suspend fun deactivateHabit(habitId: String) {
        dailyHabitDao.deactivateHabit(habitId)
    }

    suspend fun completeHabit(habitId: String): Int {
        val habit = dailyHabitDao.getHabitByIdSync(habitId) ?: return 0

        // Parse completed dates
        val type = object : TypeToken<List<Long>>() {}.type
        val completedDates: MutableList<Long> = gson.fromJson(habit.completedDates, type) ?: mutableListOf()

        // Add today's timestamp
        val today = System.currentTimeMillis()
        completedDates.add(today)

        // Calculate new streak
        val newStreak = calculateStreak(completedDates)

        // Update habit
        val updatedHabit = habit.copy(
            completedDates = gson.toJson(completedDates),
            streakCount = newStreak,
            longestStreak = maxOf(newStreak, habit.longestStreak)
        )

        dailyHabitDao.updateHabit(updatedHabit)

        return habit.xpReward
    }

    private fun calculateStreak(completedDates: List<Long>): Int {
        if (completedDates.isEmpty()) return 0

        val sortedDates = completedDates.sorted()
        val oneDayInMillis = 24 * 60 * 60 * 1000L
        var streak = 1
        var currentStreak = 1

        for (i in sortedDates.size - 1 downTo 1) {
            val dayDifference = (sortedDates[i] - sortedDates[i - 1]) / oneDayInMillis
            if (dayDifference <= 1) {
                currentStreak++
                streak = maxOf(streak, currentStreak)
            } else {
                currentStreak = 1
            }
        }

        return streak
    }

    suspend fun skipHabit(habitId: String, reason: String) {
        val habit = dailyHabitDao.getHabitByIdSync(habitId) ?: return

        val type = object : TypeToken<List<Map<String, Any>>>() {}.type
        val skipDates: MutableList<Map<String, Any>> = gson.fromJson(habit.skipDates, type) ?: mutableListOf()

        skipDates.add(mapOf(
            "timestamp" to System.currentTimeMillis(),
            "reason" to reason
        ))

        val updatedHabit = habit.copy(skipDates = gson.toJson(skipDates))
        dailyHabitDao.updateHabit(updatedHabit)
    }

    fun getActiveHabitCount(userId: String): Flow<Int> {
        return dailyHabitDao.getActiveHabitCount(userId)
    }
}
