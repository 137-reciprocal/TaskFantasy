package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.DailyHabit
import com.example.tq.data.repository.HabitRepository
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.data.repository.UserRepository
import com.example.tq.domain.usecases.CompleteHabitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val showCelebration: String? = null
)

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val userRepository: UserRepository,
    private val userProgressRepository: UserProgressRepository,
    private val completeHabitUseCase: CompleteHabitUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)

    val habits: StateFlow<List<DailyHabit>> = _userId
        .filterNotNull()
        .flatMapLatest { userId ->
            habitRepository.getActiveHabits(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            try {
                userRepository.getUser()
                    .filterNotNull()
                    .collect { user ->
                        _userId.value = user.id
                        _uiState.update { it.copy(isLoading = false) }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }

    fun completeHabit(habitId: String) {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch
                val result = completeHabitUseCase(habitId, userId)

                val message = if (result.isNewRecord) {
                    "New record! ${result.newStreak} day streak! +${result.xpGained} XP"
                } else {
                    "${result.newStreak} day streak! +${result.xpGained} XP"
                }

                _uiState.update { it.copy(showCelebration = message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun skipHabit(habitId: String, reason: String) {
        viewModelScope.launch {
            try {
                habitRepository.skipHabit(habitId, reason)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun deactivateHabit(habitId: String) {
        viewModelScope.launch {
            try {
                habitRepository.deactivateHabit(habitId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(showCelebration = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
