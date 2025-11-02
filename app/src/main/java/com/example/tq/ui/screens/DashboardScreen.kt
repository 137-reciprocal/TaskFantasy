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
import com.example.tq.ui.components.QuestCard
import com.example.tq.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToQuests: () -> Unit,
    onNavigateToCharacter: () -> Unit,
    onNavigateToEmergency: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCreateQuest: () -> Unit,
    onNavigateToQuestDetail: (String) -> Unit,
    onNavigateToContainers: (() -> Unit)? = null,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val dashboardData by viewModel.dashboardData.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val themeType by viewModel.themeType.collectAsState()
    val naming = viewModel.themeNaming

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(naming.getDashboardGreeting(themeType)) },
                actions = {
                    IconButton(onClick = onNavigateToEmergency) {
                        Icon(Icons.Default.Favorite, contentDescription = "Emergency Mode")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateQuest,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Quest")
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quick Entry Field
                item {
                    Spacer(modifier = Modifier.height(8.dp))

                    com.example.tq.ui.components.QuickEntryField(
                        onQuestCreated = {
                            // Quest created successfully - could show a snackbar
                        }
                    )
                }

                // Header with user progress
                item {
                    ProgressCard(
                        level = dashboardData.userLevel,
                        currentXP = dashboardData.currentXP,
                        xpToNext = dashboardData.xpToNext,
                        streak = dashboardData.currentStreak,
                        themeType = themeType,
                        naming = naming,
                        onCharacterClick = onNavigateToCharacter
                    )
                }

                // Stats and quick actions row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            title = naming.getActiveName(themeType),
                            value = "${dashboardData.activeQuestCount}",
                            icon = Icons.Default.Assignment,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToQuests
                        )
                        StatCard(
                            title = naming.getOverdueName(themeType),
                            value = "${dashboardData.overdueCount}",
                            icon = Icons.Default.Warning,
                            modifier = Modifier.weight(1f),
                            tint = if (dashboardData.overdueCount > 0)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Quick access buttons row 1
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedCard(
                            onClick = onNavigateToSettings,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Settings", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        OutlinedCard(
                            onClick = onNavigateToCharacter,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Progress", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }

                // Quick access buttons row 2
                onNavigateToContainers?.let { navigateToContainers ->
                    item {
                        OutlinedCard(
                            onClick = navigateToContainers,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = "Containers")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(naming.getContainerName(themeType, plural = true), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }

                // Today's quests section
                item {
                    Text(
                        text = naming.getTodaysSectionName(themeType),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                if (dashboardData.todaysQuests.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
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
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = naming.getEmptyQuestsMessage(themeType),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap the + button to ${naming.getCreateActionName(themeType).lowercase()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(dashboardData.todaysQuests) { quest ->
                        QuestCard(
                            quest = quest,
                            onComplete = { viewModel.onCompleteQuest(quest.id) },
                            onDefer = { viewModel.onDeferQuest(quest.id) },
                            onClick = { onNavigateToQuestDetail(quest.id) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp)) // Space for FAB
                }
            }
        }

        // Celebration dialog
        uiState.showCelebration?.let { celebration ->
            CelebrationDialog(
                celebrationData = celebration,
                onDismiss = { viewModel.onDismissCelebration() }
            )
        }

        // Emergency prompt
        if (uiState.showEmergencyPrompt) {
            AlertDialog(
                onDismissRequest = { viewModel.onDismissEmergencyPrompt() },
                icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                title = { Text("Feeling Overwhelmed?") },
                text = { Text("You have many overdue tasks. Would you like to enter Emergency Support Mode?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.onDismissEmergencyPrompt()
                        onNavigateToEmergency()
                    }) {
                        Text("Yes, Help Me")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.onDismissEmergencyPrompt() }) {
                        Text("Not Now")
                    }
                }
            )
        }
    }
}

@Composable
fun ProgressCard(
    level: Int,
    currentXP: Int,
    xpToNext: Int,
    streak: Int,
    themeType: com.example.tq.data.model.ThemeType,
    naming: com.example.tq.domain.ThemeNaming,
    onCharacterClick: () -> Unit
) {
    Card(
        onClick = onCharacterClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = naming.getLevelName(themeType, level),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (streak > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "$streak day ${naming.getStreakName(themeType).lowercase()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "View Character",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { currentXP.toFloat() / xpToNext.toFloat() },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$currentXP / $xpToNext ${naming.getXPName(themeType)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier,
        onClick = onClick ?: {},
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = tint
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CelebrationDialog(
    celebrationData: com.example.tq.domain.CelebrationData,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Star, contentDescription = null) },
        title = { Text(celebrationData.title) },
        text = {
            Column {
                Text(celebrationData.message)
                if (celebrationData.additionalRewards.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    celebrationData.additionalRewards.forEach { reward ->
                        Text("• $reward", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Awesome!")
            }
        }
    )
}
