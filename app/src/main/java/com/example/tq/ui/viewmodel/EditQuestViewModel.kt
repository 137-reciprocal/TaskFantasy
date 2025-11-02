package com.example.tq.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.data.repository.QuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditQuestUiState(
    val isLoading: Boolean = true,
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val energyRequired: EnergyLevel = EnergyLevel.MEDIUM,
    val estimatedDuration: Int = 30,
    val dueDate: Long? = null,
    val isUpdated: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class EditQuestViewModel @Inject constructor(
    private val questRepository: QuestRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val questId: String = savedStateHandle.get<String>("questId") ?: ""

    private val _uiState = MutableStateFlow(EditQuestUiState())
    val uiState = _uiState.asStateFlow()

    private var originalQuest: Quest? = null

    init {
        loadQuest()
    }

    private fun loadQuest() {
        viewModelScope.launch {
            try {
                questRepository.getQuestById(questId)
                    .filterNotNull()
                    .first()
                    .let { quest ->
                        originalQuest = quest
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                title = quest.title,
                                description = quest.description ?: "",
                                priority = quest.priority,
                                energyRequired = quest.energyRequired,
                                estimatedDuration = quest.estimatedDuration,
                                dueDate = quest.dueDate
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load quest: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updatePriority(priority: Priority) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun updateEnergyLevel(energy: EnergyLevel) {
        _uiState.update { it.copy(energyRequired = energy) }
    }

    fun updateEstimatedDuration(minutes: Int) {
        _uiState.update { it.copy(estimatedDuration = minutes) }
    }

    fun updateDueDate(timestamp: Long?) {
        _uiState.update { it.copy(dueDate = timestamp) }
    }

    fun updateQuest() {
        viewModelScope.launch {
            try {
                val quest = originalQuest ?: return@launch
                val state = _uiState.value

                if (state.title.isBlank()) {
                    _uiState.update { it.copy(error = "Title cannot be empty") }
                    return@launch
                }

                val updatedQuest = quest.copy(
                    title = state.title,
                    description = state.description.takeIf { it.isNotBlank() },
                    priority = state.priority,
                    energyRequired = state.energyRequired,
                    estimatedDuration = state.estimatedDuration,
                    dueDate = state.dueDate,
                    updatedAt = System.currentTimeMillis()
                )

                questRepository.updateQuest(updatedQuest)
                _uiState.update { it.copy(isUpdated = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
