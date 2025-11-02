package com.example.tq.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tq.data.repository.QuestRepository
import com.example.tq.ui.components.EnergyChip
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestDetailScreen(
    questId: String,
    onNavigateBack: () -> Unit,
    onEdit: () -> Unit
) {
    val viewModel: QuestDetailViewModel = hiltViewModel()

    LaunchedEffect(questId) {
        viewModel.loadQuest(questId)
    }

    val quest by viewModel.quest.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quest Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        }
    ) { paddingValues ->
        quest?.let { q ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = q.title,
                    style = MaterialTheme.typography.headlineMedium
                )

                if (q.description != null) {
                    Card {
                        Text(
                            text = q.description,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Priority", style = MaterialTheme.typography.labelSmall)
                            Text(q.priority.name, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Energy", style = MaterialTheme.typography.labelSmall)
                            EnergyChip(energyLevel = q.energyRequired)
                        }
                    }
                }

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Estimated Duration", style = MaterialTheme.typography.labelSmall)
                        Text("${q.estimatedDuration} minutes", style = MaterialTheme.typography.titleMedium)
                    }
                }

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("XP Reward", style = MaterialTheme.typography.labelSmall)
                        Row {
                            Icon(Icons.Default.Star, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${q.xpReward} XP", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                if (q.timesDeferred > 0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Times Deferred", style = MaterialTheme.typography.labelSmall)
                            Text("${q.timesDeferred}", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { viewModel.startQuest(questId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Quest")
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@HiltViewModel
class QuestDetailViewModel @Inject constructor(
    private val questRepository: QuestRepository
) : ViewModel() {

    private val _quest = MutableStateFlow<com.example.tq.data.local.entities.Quest?>(null)
    val quest = _quest.asStateFlow()

    fun loadQuest(questId: String) {
        viewModelScope.launch {
            questRepository.getQuestById(questId)
                .filterNotNull()
                .collect { _quest.value = it }
        }
    }

    fun startQuest(questId: String) {
        viewModelScope.launch {
            val quest = questRepository.getQuestByIdSync(questId) ?: return@launch
            questRepository.updateQuest(
                quest.copy(startedAt = System.currentTimeMillis())
            )
        }
    }
}
