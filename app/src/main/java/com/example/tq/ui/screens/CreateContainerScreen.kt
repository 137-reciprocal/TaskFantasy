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
import com.example.tq.ui.viewmodel.CreateContainerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateContainerScreen(
    onNavigateBack: () -> Unit,
    onContainerCreated: () -> Unit,
    viewModel: CreateContainerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) {
            onContainerCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create ${uiState.containerTypeName}") },  // "Create Adventure", "Create Raid", etc.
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
            // Name
            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("${uiState.containerTypeName} Name") },
                placeholder = {
                    Text(when (uiState.containerTypeName) {
                        "Adventure" -> "The Chamber of Secrets"
                        "Raid" -> "Journey to Mordor"
                        "Mission" -> "Operation: Protect Earth"
                        else -> "Backend Refactoring Project"
                    })
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Description
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDescription(it) },
                label = { Text("Description (Optional)") },
                placeholder = { Text("What is this ${uiState.containerTypeName.lowercase()} about?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            // Difficulty
            Text(
                text = "Difficulty",
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Easy", "Medium", "Hard", "Legendary").forEach { difficulty ->
                    FilterChip(
                        selected = uiState.difficulty == difficulty.lowercase(),
                        onClick = { viewModel.updateDifficulty(difficulty.lowercase()) },
                        label = { Text(difficulty) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Group related quests together in ${uiState.containerTypeName.lowercase()}s for better organization!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Error message
            uiState.error?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Create button
            Button(
                onClick = { viewModel.createContainer() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.name.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create ${uiState.containerTypeName}")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
