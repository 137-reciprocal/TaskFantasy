package com.example.tq.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.data.model.QuestStatus
import com.example.tq.data.repository.QuestRepository
import com.example.tq.data.repository.UserRepository
import com.example.tq.domain.usecases.CompleteQuestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestListUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val filterBy: String = "all"
)

@HiltViewModel
class QuestViewModel @Inject constructor(
    private val questRepository: QuestRepository,
    private val userRepository: UserRepository,
    private val completeQuestUseCase: CompleteQuestUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestListUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)

    val quests: StateFlow<List<Quest>> = _userId
        .filterNotNull()
        .flatMapLatest { userId ->
            questRepository.getActiveQuests(userId)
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

    fun completeQuest(questId: String) {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch
                completeQuestUseCase(questId, userId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun deferQuest(questId: String) {
        viewModelScope.launch {
            try {
                questRepository.deferQuest(questId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun deleteQuest(quest: Quest) {
        viewModelScope.launch {
            try {
                questRepository.deleteQuest(quest)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

@HiltViewModel
class CreateQuestViewModel @Inject constructor(
    private val questRepository: QuestRepository,
    private val userRepository: UserRepository,
    private val containerRepository: com.example.tq.data.repository.QuestContainerRepository,
    val themeNaming: com.example.tq.domain.ThemeNaming
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateQuestUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)
    private val _themeType = MutableStateFlow(com.example.tq.data.model.ThemeType.HOGWARTS)

    val themeType: StateFlow<com.example.tq.data.model.ThemeType> = _themeType.asStateFlow()

    val availableContainers: StateFlow<List<com.example.tq.data.local.entities.QuestContainer>> = _userId
        .filterNotNull()
        .flatMapLatest { userId ->
            containerRepository.getActiveContainers(userId)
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
            userRepository.getUser()
                .filterNotNull()
                .collect { user ->
                    _userId.value = user.id
                    _themeType.value = user.themePreference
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

    fun selectContainer(containerId: String?) {
        _uiState.update { it.copy(selectedContainerId = containerId) }
    }

    fun showCreateContainerDialog() {
        _uiState.update { it.copy(showCreateContainerDialog = true) }
    }

    fun hideCreateContainerDialog() {
        _uiState.update { it.copy(showCreateContainerDialog = false, newContainerName = "") }
    }

    fun updateNewContainerName(name: String) {
        _uiState.update { it.copy(newContainerName = name) }
    }

    fun createContainerInline() {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch
                val containerName = _uiState.value.newContainerName

                if (containerName.isBlank()) {
                    return@launch
                }

                val newContainer = com.example.tq.data.local.entities.QuestContainer(
                    userId = userId,
                    name = containerName,
                    difficulty = "medium"
                )

                containerRepository.insertContainer(newContainer)

                // Select the newly created container
                _uiState.update {
                    it.copy(
                        selectedContainerId = newContainer.id,
                        showCreateContainerDialog = false,
                        newContainerName = ""
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun createQuest() {
        viewModelScope.launch {
            try {
                val user = userRepository.getUser().first() ?: return@launch
                val state = _uiState.value

                if (state.title.isBlank()) {
                    _uiState.update { it.copy(error = "Title cannot be empty") }
                    return@launch
                }

                val quest = Quest(
                    userId = user.id,
                    title = state.title,
                    description = state.description.takeIf { it.isNotBlank() },
                    priority = state.priority,
                    energyRequired = state.energyRequired,
                    estimatedDuration = state.estimatedDuration,
                    dueDate = state.dueDate,
                    containerId = state.selectedContainerId
                )

                questRepository.insertQuest(quest)

                // Update container stats if assigned to one
                state.selectedContainerId?.let { containerId ->
                    containerRepository.updateContainerStats(containerId, user.id)
                }

                _uiState.update { it.copy(isCreated = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

data class CreateQuestUiState(
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val energyRequired: EnergyLevel = EnergyLevel.MEDIUM,
    val estimatedDuration: Int = 30,
    val dueDate: Long? = null,
    val selectedContainerId: String? = null,
    val showCreateContainerDialog: Boolean = false,
    val newContainerName: String = "",
    val isCreated: Boolean = false,
    val error: String? = null
)
