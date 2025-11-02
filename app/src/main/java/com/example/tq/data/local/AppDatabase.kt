package com.example.tq.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.tq.data.local.dao.*
import com.example.tq.data.local.entities.*

@Database(
    entities = [
        User::class,
        UserProfile::class,
        Quest::class,
        DailyHabit::class,
        Reward::class,
        EmergencySupportLog::class,
        QuestContainer::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun questDao(): QuestDao
    abstract fun dailyHabitDao(): DailyHabitDao
    abstract fun rewardDao(): RewardDao
    abstract fun emergencySupportLogDao(): EmergencySupportLogDao
    abstract fun questContainerDao(): QuestContainerDao

    companion object {
        const val DATABASE_NAME = "hogwarts_task_manager_db"
    }
}
