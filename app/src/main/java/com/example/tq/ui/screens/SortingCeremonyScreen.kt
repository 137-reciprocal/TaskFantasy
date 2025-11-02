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
import com.example.tq.data.model.ThemeType
import com.example.tq.ui.viewmodel.OnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortingCeremonyScreen(
    onComplete: (String) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onComplete(uiState.selectedFaction ?: "Gryffindor")
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Welcome, Adventurer!",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Choose your theme to begin your journey",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Theme selection cards
            ThemeSelectionCard(
                title = "Hogwarts",
                description = "Join a house and learn magic",
                factions = listOf("Gryffindor", "Slytherin", "Ravenclaw", "Hufflepuff"),
                selected = uiState.selectedTheme == ThemeType.HOGWARTS,
                onSelect = { faction ->
                    viewModel.selectFaction(faction, ThemeType.HOGWARTS)
                }
            )

            ThemeSelectionCard(
                title = "Middle Earth",
                description = "Adventure through the Shire",
                factions = listOf("Hobbit", "Elf", "Dwarf", "Wizard"),
                selected = uiState.selectedTheme == ThemeType.MIDDLE_EARTH,
                onSelect = { faction ->
                    viewModel.selectFaction(faction, ThemeType.MIDDLE_EARTH)
                }
            )

            ThemeSelectionCard(
                title = "MCU",
                description = "Become a superhero",
                factions = listOf("Avenger", "Guardian", "Defender", "Agent"),
                selected = uiState.selectedTheme == ThemeType.MCU,
                onSelect = { faction ->
                    viewModel.selectFaction(faction, ThemeType.MCU)
                }
            )

            ThemeSelectionCard(
                title = "Professional",
                description = "Keep it clean and focused",
                factions = listOf("Productive", "Efficient", "Organized", "Focused"),
                selected = uiState.selectedTheme == ThemeType.PROFESSIONAL,
                onSelect = { faction ->
                    viewModel.selectFaction(faction, ThemeType.PROFESSIONAL)
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.completeOnboarding() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.selectedFaction != null
            ) {
                Text("Begin Your Adventure")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionCard(
    title: String,
    description: String,
    factions: List<String>,
    selected: Boolean,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                factions.forEach { faction ->
                    TextButton(
                        onClick = { onSelect(faction) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(faction)
                    }
                }
            }
        }
    }
}
