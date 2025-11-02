package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.QuestContainer
import com.example.tq.data.model.ThemeType
import com.example.tq.data.repository.QuestContainerRepository
import com.example.tq.data.repository.UserRepository
import com.example.tq.domain.ThemeNaming
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContainerUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val containerName: String = "Projects",  // Changes based on theme
    val themeType: ThemeType = ThemeType.HOGWARTS
)

@HiltViewModel
class ContainerViewModel @Inject constructor(
    private val containerRepository: QuestContainerRepository,
    private val userRepository: UserRepository,
    private val themeNaming: ThemeNaming
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContainerUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)

    val containers: StateFlow<List<QuestContainer>> = _userId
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
            try {
                userRepository.getUser()
                    .filterNotNull()
                    .collect { user ->
                        _userId.value = user.id
                        val containerName = themeNaming.getContainerName(user.themePreference, plural = true)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                containerName = containerName,
                                themeType = user.themePreference
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }

    fun deleteContainer(container: QuestContainer) {
        viewModelScope.launch {
            try {
                containerRepository.deleteContainer(container)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

@HiltViewModel
class CreateContainerViewModel @Inject constructor(
    private val containerRepository: QuestContainerRepository,
    private val userRepository: UserRepository,
    private val themeNaming: ThemeNaming
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateContainerUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            val user = userRepository.getUser().first() ?: return@launch
            val containerName = themeNaming.getContainerName(user.themePreference, plural = false)
            _uiState.update { it.copy(containerTypeName = containerName) }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updateDifficulty(difficulty: String) {
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun createContainer() {
        viewModelScope.launch {
            try {
                val user = userRepository.getUser().first() ?: return@launch
                val state = _uiState.value

                if (state.name.isBlank()) {
                    _uiState.update { it.copy(error = "Name cannot be empty") }
                    return@launch
                }

                val container = QuestContainer(
                    userId = user.id,
                    name = state.name,
                    description = state.description.takeIf { it.isNotBlank() },
                    difficulty = state.difficulty
                )

                containerRepository.insertContainer(container)
                _uiState.update { it.copy(isCreated = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

data class CreateContainerUiState(
    val name: String = "",
    val description: String = "",
    val difficulty: String = "medium",
    val containerTypeName: String = "Project",  // Changes based on theme
    val isCreated: Boolean = false,
    val error: String? = null
)
