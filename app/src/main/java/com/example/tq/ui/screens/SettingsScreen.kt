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
import com.example.tq.data.model.ColorIntensity
import com.example.tq.data.model.ColorMode
import com.example.tq.data.model.ThemeType
import com.example.tq.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            uiState.user?.let { user ->
                // Theme Selection
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.titleLarge
                )

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ThemeType.values().forEach { theme ->
                            RadioButtonRow(
                                text = theme.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                                selected = user.themePreference == theme,
                                onClick = { viewModel.updateTheme(theme) }
                            )
                        }
                    }
                }

                // Color Mode
                Text(
                    text = "Color Mode",
                    style = MaterialTheme.typography.titleLarge
                )

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ColorMode.values().forEach { mode ->
                            RadioButtonRow(
                                text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                selected = user.colorMode == mode,
                                onClick = { viewModel.updateColorMode(mode) }
                            )
                        }
                    }
                }

                // Color Intensity
                Text(
                    text = "Color Intensity",
                    style = MaterialTheme.typography.titleLarge
                )

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ColorIntensity.values().forEach { intensity ->
                            RadioButtonRow(
                                text = intensity.name.lowercase().replaceFirstChar { it.uppercase() },
                                selected = user.colorIntensity == intensity,
                                onClick = { viewModel.updateColorIntensity(intensity) }
                            )
                        }
                    }
                }

                // Animation Duration
                Text(
                    text = "Animation Speed",
                    style = MaterialTheme.typography.titleLarge
                )

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Slider(
                            value = user.animationDuration.toFloat(),
                            onValueChange = { viewModel.updateAnimationDuration(it.toInt()) },
                            valueRange = 0f..500f,
                            steps = 4
                        )
                        Text(
                            text = when {
                                user.animationDuration == 0 -> "No animations"
                                user.animationDuration < 200 -> "Fast"
                                user.animationDuration < 400 -> "Normal"
                                else -> "Slow"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Quick Entry Settings
                Text(
                    text = "Quick Entry",
                    style = MaterialTheme.typography.titleLarge
                )

                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show Preview", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Confirm parsed values before creating",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = user.quickEntryPreview,
                                onCheckedChange = { viewModel.updateQuickEntryPreview(it) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // App Info
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Hogwarts Task Manager",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Version 1.0.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Built for neurodivergent users with compassion and care.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RadioButtonRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
