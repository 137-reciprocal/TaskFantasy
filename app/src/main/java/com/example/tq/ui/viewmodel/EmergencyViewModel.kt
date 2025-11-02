package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.MoodOption
import com.example.tq.data.repository.EmergencyModeRepository
import com.example.tq.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmergencyUiState(
    val isActive: Boolean = false,
    val selectedMood: MoodOption? = null,
    val questsDeferred: Int = 0,
    val suggestedQuest: Quest? = null,
    val breathingExerciseActive: Boolean = false,
    val logId: String? = null
)

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    private val emergencyModeRepository: EmergencyModeRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyUiState())
    val uiState = _uiState.asStateFlow()

    private var startTime: Long = 0

    fun activateEmergencyMode() {
        viewModelScope.launch {
            try {
                val user = userRepository.getUser().first() ?: return@launch

                startTime = System.currentTimeMillis()
                val logId = emergencyModeRepository.triggerEmergencyMode(user.id, "user_initiated")

                _uiState.update {
                    it.copy(
                        isActive = true,
                        logId = logId
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectMood(mood: MoodOption) {
        _uiState.update { it.copy(selectedMood = mood) }
    }

    fun startBreathingExercise() {
        _uiState.update { it.copy(breathingExerciseActive = true) }
    }

    fun stopBreathingExercise() {
        _uiState.update { it.copy(breathingExerciseActive = false) }
    }

    fun deferAllTasks() {
        viewModelScope.launch {
            try {
                val user = userRepository.getUser().first() ?: return@launch
                val count = emergencyModeRepository.deferAllActiveQuests(user.id)

                _uiState.update { it.copy(questsDeferred = count) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun suggestOneTinyTask() {
        viewModelScope.launch {
            try {
                val user = userRepository.getUser().first() ?: return@launch
                val quest = emergencyModeRepository.suggestOneTinyTask(user.id)

                _uiState.update { it.copy(suggestedQuest = quest) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun exitEmergencyMode() {
        viewModelScope.launch {
            try {
                val logId = _uiState.value.logId ?: return@launch
                val duration = ((System.currentTimeMillis() - startTime) / 60000).toInt()

                emergencyModeRepository.exitEmergencyMode(logId, duration)

                _uiState.update {
                    EmergencyUiState() // Reset state
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
