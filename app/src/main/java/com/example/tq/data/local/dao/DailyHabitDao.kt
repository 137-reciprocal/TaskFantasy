package com.example.tq.data.local.dao

import androidx.room.*
import com.example.tq.data.local.entities.DailyHabit
import com.example.tq.data.model.TimeOfDay
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyHabitDao {
    @Query("SELECT * FROM daily_habits WHERE userId = :userId AND active = 1 ORDER BY timeOfDay")
    fun getActiveHabits(userId: String): Flow<List<DailyHabit>>

    @Query("SELECT * FROM daily_habits WHERE userId = :userId AND active = 1 AND timeOfDay = :timeOfDay")
    fun getHabitsByTimeOfDay(userId: String, timeOfDay: TimeOfDay): Flow<List<DailyHabit>>

    @Query("SELECT * FROM daily_habits WHERE id = :habitId")
    fun getHabitById(habitId: String): Flow<DailyHabit?>

    @Query("SELECT * FROM daily_habits WHERE id = :habitId")
    suspend fun getHabitByIdSync(habitId: String): DailyHabit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: DailyHabit)

    @Update
    suspend fun updateHabit(habit: DailyHabit)

    @Delete
    suspend fun deleteHabit(habit: DailyHabit)

    @Query("UPDATE daily_habits SET active = 0 WHERE id = :habitId")
    suspend fun deactivateHabit(habitId: String)

    @Query("UPDATE daily_habits SET streakCount = :streak, longestStreak = CASE WHEN :streak > longestStreak THEN :streak ELSE longestStreak END WHERE id = :habitId")
    suspend fun updateStreak(habitId: String, streak: Int)

    @Query("SELECT COUNT(*) FROM daily_habits WHERE userId = :userId AND active = 1")
    fun getActiveHabitCount(userId: String): Flow<Int>
}
