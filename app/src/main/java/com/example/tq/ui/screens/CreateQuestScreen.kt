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
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.ui.viewmodel.CreateQuestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQuestScreen(
    onNavigateBack: () -> Unit,
    onQuestCreated: () -> Unit,
    viewModel: CreateQuestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val themeType by viewModel.themeType.collectAsState()
    val availableContainers by viewModel.availableContainers.collectAsState()
    val naming = viewModel.themeNaming

    var useQuickEntry by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) {
            onQuestCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${naming.getCreateActionName(themeType)}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { useQuickEntry = !useQuickEntry }) {
                        Icon(
                            if (useQuickEntry) Icons.Default.EditNote else Icons.Default.TextFields,
                            contentDescription = if (useQuickEntry) "Switch to Full Form" else "Switch to Quick Entry"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (useQuickEntry) {
            // Quick Entry Mode
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Quick Entry Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Type everything in one line!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                com.example.tq.ui.components.QuickEntryField(
                    onQuestCreated = onQuestCreated
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tip: Tap the ? icon for syntax help, or toggle back to full form using the icon above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Full Form Mode
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                label = { Text("${naming.getQuestName(themeType)} Title") },
                placeholder = {
                    Text(
                        when (themeType) {
                            com.example.tq.data.model.ThemeType.HOGWARTS -> "Potions Essay"
                            com.example.tq.data.model.ThemeType.MIDDLE_EARTH -> "Defend the Shire"
                            com.example.tq.data.model.ThemeType.MCU -> "Infiltrate HYDRA Base"
                            com.example.tq.data.model.ThemeType.PROFESSIONAL -> "Complete quarterly report"
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Description
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDescription(it) },
                label = { Text("Description (Optional)") },
                placeholder = { Text("Add more details...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            // Container Selection
            Text(
                text = naming.getContainerName(themeType) + " (Optional)",
                style = MaterialTheme.typography.titleSmall
            )

            var expandedContainerDropdown by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expandedContainerDropdown,
                onExpandedChange = { expandedContainerDropdown = it }
            ) {
                OutlinedTextField(
                    value = availableContainers.find { it.id == uiState.selectedContainerId }?.name
                        ?: "None - Individual ${naming.getQuestName(themeType)}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Assign to ${naming.getContainerName(themeType)}") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedContainerDropdown)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedContainerDropdown,
                    onDismissRequest = { expandedContainerDropdown = false }
                ) {
                    // None option
                    DropdownMenuItem(
                        text = { Text("None - Individual ${naming.getQuestName(themeType)}") },
                        onClick = {
                            viewModel.selectContainer(null)
                            expandedContainerDropdown = false
                        }
                    )

                    HorizontalDivider()

                    // Create new option
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Create New ${naming.getContainerName(themeType)}")
                            }
                        },
                        onClick = {
                            expandedContainerDropdown = false
                            viewModel.showCreateContainerDialog()
                        }
                    )

                    if (availableContainers.isNotEmpty()) {
                        HorizontalDivider()
                    }

                    // Existing containers
                    availableContainers.forEach { container ->
                        DropdownMenuItem(
                            text = { Text(container.name) },
                            onClick = {
                                viewModel.selectContainer(container.id)
                                expandedContainerDropdown = false
                            }
                        )
                    }
                }
            }

            // Priority
            Text(
                text = "Priority",
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Priority.values().forEach { priority ->
                    FilterChip(
                        selected = uiState.priority == priority,
                        onClick = { viewModel.updatePriority(priority) },
                        label = { Text(priority.name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Energy Level
            Text(
                text = "Energy Required",
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnergyLevel.values().forEach { energy ->
                    FilterChip(
                        selected = uiState.energyRequired == energy,
                        onClick = { viewModel.updateEnergyLevel(energy) },
                        label = { Text(energy.name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Estimated Duration
            Text(
                text = naming.getDurationName(themeType),
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.estimatedDuration.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { minutes ->
                            viewModel.updateEstimatedDuration(minutes)
                        }
                    },
                    label = { Text("Minutes") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                // Quick duration buttons
                listOf(15, 30, 60).forEach { minutes ->
                    OutlinedButton(
                        onClick = { viewModel.updateEstimatedDuration(minutes) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("${minutes}m")
                    }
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
                onClick = { viewModel.createQuest() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.title.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(naming.getCreateActionName(themeType))
            }

            Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Inline Container Creation Dialog (only for full form)
        if (!useQuickEntry && uiState.showCreateContainerDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.hideCreateContainerDialog() },
                icon = { Icon(Icons.Default.Folder, contentDescription = null) },
                title = { Text("Create New ${naming.getContainerName(themeType)}") },
                text = {
                    OutlinedTextField(
                        value = uiState.newContainerName,
                        onValueChange = { viewModel.updateNewContainerName(it) },
                        label = { Text("${naming.getContainerName(themeType)} Name") },
                        placeholder = {
                            Text(
                                when (themeType) {
                                    com.example.tq.data.model.ThemeType.HOGWARTS -> "The Tri-Wizard Tournament"
                                    com.example.tq.data.model.ThemeType.MIDDLE_EARTH -> "Journey to Mordor"
                                    com.example.tq.data.model.ThemeType.MCU -> "Operation: Defend Earth"
                                    com.example.tq.data.model.ThemeType.PROFESSIONAL -> "Q4 Objectives"
                                }
                            )
                        },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.createContainerInline() },
                        enabled = uiState.newContainerName.isNotBlank()
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.hideCreateContainerDialog() }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
