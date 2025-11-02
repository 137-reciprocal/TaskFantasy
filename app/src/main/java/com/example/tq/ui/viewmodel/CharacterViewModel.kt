package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Reward
import com.example.tq.data.local.entities.UserProfile
import com.example.tq.data.repository.RewardRepository
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharacterUiState(
    val isLoading: Boolean = true,
    val error: String? = null
)

data class CharacterData(
    val userProfile: UserProfile? = null,
    val unlockedRewards: List<Reward> = emptyList(),
    val equippedRewards: List<Reward> = emptyList()
)

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userProgressRepository: UserProgressRepository,
    private val rewardRepository: RewardRepository,
    val themeNaming: com.example.tq.domain.ThemeNaming
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)
    private val _themeType = MutableStateFlow(com.example.tq.data.model.ThemeType.HOGWARTS)

    val themeType: StateFlow<com.example.tq.data.model.ThemeType> = _themeType.asStateFlow()

    val characterData: StateFlow<CharacterData> = _userId
        .filterNotNull()
        .flatMapLatest { userId ->
            combine(
                userProgressRepository.getUserProfile(userId),
                rewardRepository.getUnlockedRewards(userId),
                rewardRepository.getEquippedRewards(userId)
            ) { profile, unlocked, equipped ->
                CharacterData(
                    userProfile = profile,
                    unlockedRewards = unlocked,
                    equippedRewards = equipped
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CharacterData()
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
                        _themeType.value = user.themePreference
                        _uiState.update { it.copy(isLoading = false) }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }
}
