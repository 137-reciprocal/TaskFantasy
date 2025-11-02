package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.local.entities.QuestContainer
import com.example.tq.data.model.Priority
import com.example.tq.data.repository.QuestContainerRepository
import com.example.tq.data.repository.QuestRepository
import com.example.tq.data.repository.UserRepository
import com.example.tq.domain.DateParser
import com.example.tq.domain.ParsedQuest
import com.example.tq.domain.QuickTextParser
import com.example.tq.domain.ThemeNaming
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuickEntryUiState(
    val quickText: String = "",
    val parsedPreview: ParsedQuest? = null,
    val showPreview: Boolean = false,
    val showSyntaxHelp: Boolean = false,
    val isCreating: Boolean = false,
    val isCreated: Boolean = false,
    val error: String? = null,
    val exampleSyntax: List<String> = emptyList()
)

@HiltViewModel
class QuickEntryViewModel @Inject constructor(
    private val questRepository: QuestRepository,
    private val containerRepository: QuestContainerRepository,
    private val userRepository: UserRepository,
    private val quickTextParser: QuickTextParser,
    private val dateParser: DateParser,
    val themeNaming: ThemeNaming
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuickEntryUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)
    private val _themeType = MutableStateFlow(com.example.tq.data.model.ThemeType.HOGWARTS)
    private val _showPreviewPreference = MutableStateFlow(true)

    val themeType: StateFlow<com.example.tq.data.model.ThemeType> = _themeType.asStateFlow()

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
                    _showPreviewPreference.value = user.quickEntryPreview

                    // Update examples based on theme
                    val examples = quickTextParser.getExampleSyntax(user.themePreference)
                    _uiState.update { it.copy(exampleSyntax = examples) }
                }
        }
    }

    fun updateQuickText(text: String) {
        _uiState.update { it.copy(quickText = text) }
    }

    fun parseAndCreate() {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch
                val text = _uiState.value.quickText

                if (text.isBlank()) {
                    _uiState.update { it.copy(error = "Please enter some text") }
                    return@launch
                }

                // Parse the text
                val parsed = quickTextParser.parse(text)

                if (parsed.title.isBlank()) {
                    _uiState.update { it.copy(error = "Could not extract a title from the text") }
                    return@launch
                }

                // Check if preview should be shown
                if (_showPreviewPreference.value) {
                    _uiState.update {
                        it.copy(
                            parsedPreview = parsed,
                            showPreview = true
                        )
                    }
                } else {
                    // Create directly without preview
                    createQuest(parsed, userId)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun confirmCreate() {
        viewModelScope.launch {
            val userId = _userId.value ?: return@launch
            val parsed = _uiState.value.parsedPreview ?: return@launch

            createQuest(parsed, userId)
        }
    }

    private suspend fun createQuest(parsed: ParsedQuest, userId: String) {
        try {
            _uiState.update { it.copy(isCreating = true) }

            // Find or create container if specified
            var containerId: String? = null
            if (parsed.containerName != null) {
                // Check if container exists
                val containers = containerRepository.getActiveContainers(userId).first()
                val existingContainer = containers.find {
                    it.name.equals(parsed.containerName, ignoreCase = true)
                }

                containerId = if (existingContainer != null) {
                    existingContainer.id
                } else {
                    // Create new container
                    val newContainer = QuestContainer(
                        userId = userId,
                        name = parsed.containerName,
                        difficulty = when (parsed.priority) {
                            Priority.CRITICAL -> "legendary"
                            Priority.HIGH -> "hard"
                            Priority.MEDIUM -> "medium"
                            Priority.LOW -> "easy"
                        }
                    )
                    containerRepository.insertContainer(newContainer)
                    newContainer.id
                }
            }

            // Create the quest
            val quest = Quest(
                userId = userId,
                title = parsed.title,
                description = parsed.description,
                context = parsed.context,
                energyRequired = parsed.energy,
                estimatedDuration = parsed.duration,
                priority = parsed.priority,
                dueDate = parsed.dueDate,
                containerId = containerId,
                tags = if (parsed.tags.isNotEmpty()) {
                    com.google.gson.Gson().toJson(parsed.tags)
                } else "[]"
            )

            questRepository.insertQuest(quest)

            // Update container stats if assigned
            containerId?.let { id ->
                containerRepository.updateContainerStats(id, userId)
            }

            _uiState.update {
                it.copy(
                    isCreating = false,
                    isCreated = true,
                    showPreview = false,
                    quickText = "",
                    parsedPreview = null
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isCreating = false,
                    error = e.message
                )
            }
        }
    }

    fun dismissPreview() {
        _uiState.update {
            it.copy(
                showPreview = false,
                parsedPreview = null
            )
        }
    }

    fun showSyntaxHelp() {
        _uiState.update { it.copy(showSyntaxHelp = true) }
    }

    fun hideSyntaxHelp() {
        _uiState.update { it.copy(showSyntaxHelp = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetCreated() {
        _uiState.update { it.copy(isCreated = false) }
    }

    fun setShowPreviewPreference(show: Boolean) {
        _showPreviewPreference.value = show
    }
}
