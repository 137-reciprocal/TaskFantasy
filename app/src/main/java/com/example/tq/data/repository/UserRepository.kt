package com.example.tq.data.repository

import com.example.tq.data.local.dao.UserDao
import com.example.tq.data.local.entities.User
import com.example.tq.data.model.ColorIntensity
import com.example.tq.data.model.ColorMode
import com.example.tq.data.model.ThemeType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao
) {
    fun getUser(): Flow<User?> {
        return userDao.getUser()
    }

    fun getUserById(userId: String): Flow<User?> {
        return userDao.getUserById(userId)
    }

    suspend fun getUserByIdSync(userId: String): User? {
        return userDao.getUserByIdSync(userId)
    }

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    suspend fun updateTheme(user: User, theme: ThemeType) {
        userDao.updateUser(user.copy(themePreference = theme))
    }

    suspend fun updateColorMode(user: User, colorMode: ColorMode) {
        userDao.updateUser(user.copy(colorMode = colorMode))
    }

    suspend fun updateColorIntensity(user: User, intensity: ColorIntensity) {
        userDao.updateUser(user.copy(colorIntensity = intensity))
    }

    suspend fun updateFaction(user: User, faction: String) {
        userDao.updateUser(user.copy(faction = faction))
    }

    suspend fun completeOnboarding(user: User) {
        userDao.updateUser(user.copy(onboardingCompleted = true))
    }

    suspend fun getUserCount(): Int {
        return userDao.getUserCount()
    }

    suspend fun hasUser(): Boolean {
        return getUserCount() > 0
    }
}
