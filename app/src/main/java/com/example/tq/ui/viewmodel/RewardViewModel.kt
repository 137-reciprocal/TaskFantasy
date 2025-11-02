package com.example.tq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Reward
import com.example.tq.data.model.RewardType
import com.example.tq.data.repository.RewardRepository
import com.example.tq.data.repository.UserProgressRepository
import com.example.tq.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RewardUiState(
    val isLoading: Boolean = true,
    val currentLevel: Int = 1,
    val error: String? = null,
    val selectedTab: Int = 0  // 0 = Available, 1 = Unlocked
)

@HiltViewModel
class RewardViewModel @Inject constructor(
    private val rewardRepository: RewardRepository,
    private val userRepository: UserRepository,
    private val userProgressRepository: UserProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RewardUiState())
    val uiState = _uiState.asStateFlow()

    private val _userId = MutableStateFlow<String?>(null)

    val unlockedRewards: StateFlow<List<Reward>> = _userId
        .filterNotNull()
        .flatMapLatest { userId ->
            rewardRepository.getUnlockedRewards(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val availableRewards: StateFlow<List<Reward>> = _userId
        .filterNotNull()
        .combine(uiState.map { it.currentLevel }) { userId, level ->
            Pair(userId, level)
        }
        .flatMapLatest { (userId, level) ->
            rewardRepository.getAvailableRewards(userId, level)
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

                        // Get user level
                        val profile = userProgressRepository.getUserProfileSync(user.id)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentLevel = profile?.level ?: 1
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

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun equipReward(rewardId: String, rewardType: RewardType) {
        viewModelScope.launch {
            try {
                val userId = _userId.value ?: return@launch
                rewardRepository.equipReward(userId, rewardId, rewardType)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
