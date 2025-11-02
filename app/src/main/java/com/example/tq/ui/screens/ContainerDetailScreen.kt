package com.example.tq.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.local.entities.QuestContainer
import com.example.tq.data.repository.QuestContainerRepository
import com.example.tq.data.repository.QuestRepository
import com.example.tq.ui.components.QuestCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContainerDetailScreen(
    containerId: String,
    onNavigateBack: () -> Unit,
    onNavigateToCreateQuest: () -> Unit,
    onNavigateToQuestDetail: (String) -> Unit,
    viewModel: ContainerDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(containerId) {
        viewModel.loadContainer(containerId)
    }

    val container by viewModel.container.collectAsState()
    val quests by viewModel.quests.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(container?.name ?: "Loading...") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateQuest,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Quest")
            }
        }
    ) { paddingValues ->
        container?.let { cont ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Container header info
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            cont.description?.let { desc ->
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Progress
                                Column {
                                    Text("Progress", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "${cont.completedQuests}/${cont.totalQuests}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Total XP
                                Column {
                                    Text("Total XP", style = MaterialTheme.typography.labelSmall)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "${cont.totalXPReward}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                // Difficulty
                                Column {
                                    Text("Difficulty", style = MaterialTheme.typography.labelSmall)
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Text(
                                            text = cont.difficulty.uppercase(),
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Progress bar
                            if (cont.totalQuests > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { cont.completedQuests.toFloat() / cont.totalQuests.toFloat() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Quests header
                item {
                    Text(
                        text = "Quests",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                if (quests.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assignment,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No Quests Yet",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Add quests to this ${cont.name}!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(quests, key = { it.id }) { quest ->
                        QuestCard(
                            quest = quest,
                            onComplete = { viewModel.completeQuest(quest.id) },
                            onDefer = { viewModel.deferQuest(quest.id) },
                            onClick = { onNavigateToQuestDetail(quest.id) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@HiltViewModel
class ContainerDetailViewModel @Inject constructor(
    private val containerRepository: QuestContainerRepository,
    private val questRepository: QuestRepository
) : ViewModel() {

    private val _container = MutableStateFlow<QuestContainer?>(null)
    val container = _container.asStateFlow()

    private val _quests = MutableStateFlow<List<Quest>>(emptyList())
    val quests = _quests.asStateFlow()

    fun loadContainer(containerId: String) {
        viewModelScope.launch {
            containerRepository.getContainerById(containerId)
                .filterNotNull()
                .collect { cont ->
                    _container.value = cont
                    // Load quests for this container
                    loadQuestsForContainer(containerId, cont.userId)
                }
        }
    }

    private fun loadQuestsForContainer(containerId: String, userId: String) {
        viewModelScope.launch {
            questRepository.getActiveQuests(userId)
                .collect { allQuests ->
                    _quests.value = allQuests.filter { it.containerId == containerId }
                }
        }
    }

    fun completeQuest(questId: String) {
        viewModelScope.launch {
            val quest = questRepository.getQuestByIdSync(questId) ?: return@launch
            questRepository.completeQuest(questId)

            // Update container stats
            quest.containerId?.let { containerId ->
                containerRepository.incrementCompletedQuests(containerId)
                containerRepository.updateContainerStats(containerId, quest.userId)
            }
        }
    }

    fun deferQuest(questId: String) {
        viewModelScope.launch {
            questRepository.deferQuest(questId)
        }
    }
}
