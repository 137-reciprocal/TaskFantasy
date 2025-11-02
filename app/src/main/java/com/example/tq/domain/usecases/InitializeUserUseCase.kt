package com.example.tq.domain.usecases

import com.example.tq.data.local.entities.User
import com.example.tq.data.local.entities.UserProfile
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.data.repository.UserRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class InitializeUserUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val userProgressRepository: UserProgressRepository
) {
    suspend operator fun invoke() {
        // Check if user already exists
        if (userRepository.hasUser()) {
            // User exists, but ensure profile exists too
            val user = userRepository.getUser().first() ?: return
            val profile = userProgressRepository.getUserProfileSync(user.id)

            if (profile == null) {
                // User exists but no profile - create it
                val userProfile = UserProfile(userId = user.id)
                userProgressRepository.insertUserProfile(userProfile)
            }
            return
        }

        // Create default user
        val user = User(
            username = "Adventurer",
            email = "adventurer@hogwarts.com"
        )

        userRepository.insertUser(user)

        // Create user profile
        val userProfile = UserProfile(
            userId = user.id
        )

        userProgressRepository.insertUserProfile(userProfile)
    }
}
