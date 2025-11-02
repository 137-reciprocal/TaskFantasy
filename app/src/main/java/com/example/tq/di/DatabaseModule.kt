package com.example.tq.di

import android.content.Context
import androidx.room.Room
import com.example.tq.data.local.AppDatabase
import com.example.tq.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // For development; use proper migrations in production
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao {
        return database.userProfileDao()
    }

    @Provides
    @Singleton
    fun provideQuestDao(database: AppDatabase): QuestDao {
        return database.questDao()
    }

    @Provides
    @Singleton
    fun provideDailyHabitDao(database: AppDatabase): DailyHabitDao {
        return database.dailyHabitDao()
    }

    @Provides
    @Singleton
    fun provideRewardDao(database: AppDatabase): RewardDao {
        return database.rewardDao()
    }

    @Provides
    @Singleton
    fun provideEmergencySupportLogDao(database: AppDatabase): EmergencySupportLogDao {
        return database.emergencySupportLogDao()
    }

    @Provides
    @Singleton
    fun provideQuestContainerDao(database: AppDatabase): QuestContainerDao {
        return database.questContainerDao()
    }
}
