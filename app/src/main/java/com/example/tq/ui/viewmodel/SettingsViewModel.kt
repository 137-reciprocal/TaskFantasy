package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.User
import com.example.tq.data.model.ColorIntensity
import com.example.tq.data.model.ColorMode
import com.example.tq.data.model.ThemeType
import com.example.tq.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val error: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            try {
                userRepository.getUser()
                    .filterNotNull()
                    .collect { user ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                user = user
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    fun updateTheme(theme: ThemeType) {
        viewModelScope.launch {
            try {
                val user = _uiState.value.user ?: return@launch
                userRepository.updateTheme(user, theme)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateColorMode(mode: ColorMode) {
        viewModelScope.launch {
            try {
                val user = _uiState.value.user ?: return@launch
                userRepository.updateColorMode(user, mode)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateColorIntensity(intensity: ColorIntensity) {
        viewModelScope.launch {
            try {
                val user = _uiState.value.user ?: return@launch
                userRepository.updateColorIntensity(user, intensity)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateAnimationDuration(duration: Int) {
        viewModelScope.launch {
            try {
                val user = _uiState.value.user ?: return@launch
                userRepository.updateUser(user.copy(animationDuration = duration))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateQuickEntryPreview(enabled: Boolean) {
        viewModelScope.launch {
            try {
                val user = _uiState.value.user ?: return@launch
                userRepository.updateUser(user.copy(quickEntryPreview = enabled))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateDefaultEntryMode(mode: String) {
        viewModelScope.launch {
            try {
                val user = _uiState.value.user ?: return@launch
                userRepository.updateUser(user.copy(defaultEntryMode = mode))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
