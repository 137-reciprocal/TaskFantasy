package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.model.ThemeType
import com.example.tq.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val selectedFaction: String? = null,
    val selectedTheme: ThemeType = ThemeType.HOGWARTS,
    val isComplete: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()

    fun selectFaction(faction: String, theme: ThemeType) {
        _uiState.update {
            it.copy(
                selectedFaction = faction,
                selectedTheme = theme
            )
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            try {
                val user = userRepository.getUser().first() ?: return@launch
                val faction = _uiState.value.selectedFaction ?: return@launch
                val theme = _uiState.value.selectedTheme

                // Single atomic update to avoid race conditions
                val updatedUser = user.copy(
                    faction = faction,
                    themePreference = theme,
                    onboardingCompleted = true
                )
                userRepository.updateUser(updatedUser)

                _uiState.update { it.copy(isComplete = true) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
