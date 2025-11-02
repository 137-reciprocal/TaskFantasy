package com.example.tq.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tq.data.model.MoodOption
import com.example.tq.ui.viewmodel.EmergencyViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyModeScreen(
    onExit: () -> Unit,
    viewModel: EmergencyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.activateEmergencyMode()
    }

    // Calming color scheme
    val calmingColors = lightColorScheme(
        primary = Color(0xFF5E8C61),
        surface = Color(0xFFF0F4F8),
        background = Color(0xFFF5F7FA)
    )

    MaterialTheme(colorScheme = calmingColors) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Emergency Support Mode") },
                    actions = {
                        TextButton(onClick = {
                            viewModel.exitEmergencyMode()
                            onExit()
                        }) {
                            Text("Exit")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "It's okay. You're safe.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Take a deep breath. Let's get through this together.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Breathing Exercise
                if (uiState.breathingExerciseActive) {
                    BreathingGuide(
                        onComplete = { viewModel.stopBreathingExercise() }
                    )
                } else {
                    Button(
                        onClick = { viewModel.startBreathingExercise() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Air, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Breathing Exercise")
                    }
                }

                Divider()

                Text(
                    text = "How are you feeling?",
                    style = MaterialTheme.typography.titleMedium
                )

                // Mood options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MoodOption.values().take(4).forEach { mood ->
                        OutlinedCard(
                            onClick = { viewModel.selectMood(mood) },
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (uiState.selectedMood == mood)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                text = mood.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Action buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.deferAllTasks() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.WatchLater, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Defer Everything to Tomorrow")
                    }

                    Button(
                        onClick = { viewModel.suggestOneTinyTask() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LightMode, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Just One Tiny Thing")
                    }
                }

                if (uiState.questsDeferred > 0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "Deferred ${uiState.questsDeferred} tasks. You can tackle them tomorrow.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BreathingGuide(
    onComplete: () -> Unit
) {
    var phase by remember { mutableStateOf("Breathe In") }
    var scale by remember { mutableStateOf(1f) }

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(durationMillis = 4000, easing = LinearEasing),
        label = "breathing"
    )

    LaunchedEffect(Unit) {
        repeat(5) { // 5 breathing cycles
            // Breathe in
            phase = "Breathe In"
            scale = 1.5f
            delay(4000)

            // Hold
            phase = "Hold"
            delay(2000)

            // Breathe out
            phase = "Breathe Out"
            scale = 1f
            delay(4000)

            // Pause
            phase = "Relax"
            delay(2000)
        }
        onComplete()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .scale(animatedScale)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = phase,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
