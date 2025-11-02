package com.example.tq.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.local.entities.UserProfile
import com.example.tq.data.model.QuestFilter
import com.example.tq.data.repository.EmergencyModeRepository
import com.example.tq.data.repository.QuestRepository
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.data.repository.UserRepository
import com.example.tq.domain.CelebrationData
import com.example.tq.domain.SmartQuestScheduler
import com.example.tq.domain.usecases.CompleteQuestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val selectedFilter: QuestFilter = QuestFilter.ALL,
    val showCelebration: CelebrationData? = null,
    val showEmergencyPrompt: Boolean = false
)

data class DashboardData(
    val todaysQuests: List<Quest> = emptyList(),
    val userLevel: Int = 1,
    val currentXP: Int = 0,
    val xpToNext: Int = 100,
    val currentStreak: Int = 0,
    val activeQuestCount: Int = 0,
    val overdueCount: Int = 0,
    val completedTodayCount: Int = 0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val questRepository: QuestRepository,
    private val userRepository: UserRepository,
    private val userProgressRepository: UserProgressRepository,
    private val emergencyModeRepository: EmergencyModeRepository,
    private val completeQuestUseCase: CompleteQuestUseCase,
    private val smartQuestScheduler: SmartQuestScheduler,
    val themeNaming: com.example.tq.domain.ThemeNaming,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)
    private val _themeType = MutableStateFlow(com.example.tq.data.model.ThemeType.HOGWARTS)

    val dashboardData: StateFlow<DashboardData> = _userId
        .filterNotNull()
        .flatMapLatest { userId ->
            combine(
                questRepository.getTodaysQuests(userId),
                questRepository.getOverdueQuests(userId),
                questRepository.getActiveQuestCount(userId),
                userProgressRepository.getUserProfile(userId)
            ) { todaysQuests, overdueQuests, activeCount, profile ->
                // Defensive: if profile is null, create it
                if (profile == null) {
                    viewModelScope.launch {
                        val newProfile = com.example.tq.data.local.entities.UserProfile(userId = userId)
                        userProgressRepository.insertUserProfile(newProfile)
                    }
                }

                DashboardData(
                    todaysQuests = todaysQuests,
                    userLevel = profile?.level ?: 1,
                    currentXP = profile?.currentXP ?: 0,
                    xpToNext = profile?.xpToNextLevel ?: 100,
                    currentStreak = profile?.streakCurrent ?: 0,
                    activeQuestCount = activeCount,
                    overdueCount = overdueQuests.size,
                    completedTodayCount = 0
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardData()
        )

    init {
        loadUser()
    }

    val themeType: StateFlow<com.example.tq.data.model.ThemeType> = _themeType.asStateFlow()

    private fun loadUser() {
        viewModelScope.launch {
            try {
                userRepository.getUser()
                    .filterNotNull()
                    .collect { user ->
                        _userId.value = user.id
                        _themeType.value = user.themePreference
                        _uiState.update { it.copy(isLoading = false) }

                        // Check if emergency mode should be suggested
                        if (emergencyModeRepository.shouldSuggestEmergencyMode(user.id)) {
                            _uiState.update { it.copy(showEmergencyPrompt = true) }
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load user data: ${e.message}"
                    )
                }
            }
        }
    }

    fun onCompleteQuest(questId: String) {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch

                val result = completeQuestUseCase(questId, userId)

                _uiState.update {
                    it.copy(showCelebration = result.celebrationData)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Failed to complete quest: ${e.message}")
                }
            }
        }
    }

    fun onDeferQuest(questId: String) {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch

                questRepository.deferQuest(questId)
                userProgressRepository.incrementQuestsDeferred(userId)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Failed to defer quest: ${e.message}")
                }
            }
        }
    }

    fun onDismissCelebration() {
        _uiState.update { it.copy(showCelebration = null) }
    }

    fun onFilterChanged(filter: QuestFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onEmergencyModeClick() {
        // Navigation will be handled by the UI
    }

    fun onDismissEmergencyPrompt() {
        _uiState.update { it.copy(showEmergencyPrompt = false) }
    }

    fun onClearError() {
        _uiState.update { it.copy(error = null) }
    }
}
