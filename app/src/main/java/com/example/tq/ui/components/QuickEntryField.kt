package com.example.tq.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tq.domain.ParsedQuest
import com.example.tq.ui.viewmodel.QuickEntryViewModel

@Composable
fun QuickEntryField(
    onQuestCreated: () -> Unit = {},
    viewModel: QuickEntryViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val themeType by viewModel.themeType.collectAsState()
    val naming = viewModel.themeNaming

    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) {
            onQuestCreated()
            viewModel.resetCreated()
        }
    }

    Column(modifier = modifier) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Quick Add",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { viewModel.showSyntaxHelp() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Help,
                            contentDescription = "Help",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                TextField(
                    value = uiState.quickText,
                    onValueChange = { viewModel.updateQuickText(it) },
                    placeholder = {
                        Text(
                            text = uiState.exampleSyntax.firstOrNull()
                                ?: "Buy milk @store En:L T:15m due:today",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        if (uiState.quickText.isNotBlank()) {
                            IconButton(onClick = { viewModel.parseAndCreate() }) {
                                Icon(Icons.Default.Send, contentDescription = "Create")
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        // Error message
        uiState.error?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }

    // Preview Dialog
    if (uiState.showPreview && uiState.parsedPreview != null) {
        QuickEntryPreviewDialog(
            parsed = uiState.parsedPreview!!,
            themeType = themeType,
            naming = naming,
            onConfirm = { viewModel.confirmCreate() },
            onDismiss = { viewModel.dismissPreview() }
        )
    }

    // Syntax Help Dialog
    if (uiState.showSyntaxHelp) {
        AlertDialog(
            onDismissRequest = { viewModel.hideSyntaxHelp() },
            icon = { Icon(Icons.Default.Help, contentDescription = null) },
            title = { Text("Quick Entry Syntax") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Type naturally, add codes where useful!",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        """
                        @home, @work, @school → Context
                        En:H/M/L → Energy level
                        T:30m, T:1h → Duration
                        P:C/H/M/L → Priority
                        ! or !! → Quick priority

                        due:tomorrow, due:+2d, due:friday
                        project:Name → Container
                        desc:Details → Description
                        #tag → Tags
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )

                    Text("Examples:", style = MaterialTheme.typography.labelLarge)

                    uiState.exampleSyntax.take(2).forEach { example ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = example,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(8.dp),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.hideSyntaxHelp() }) {
                    Text("Got it!")
                }
            }
        )
    }
}

@Composable
fun QuickEntryPreviewDialog(
    parsed: ParsedQuest,
    themeType: com.example.tq.data.model.ThemeType,
    naming: com.example.tq.domain.ThemeNaming,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Assignment, contentDescription = null) },
        title = { Text("Confirm ${naming.getQuestName(themeType)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PreviewRow("Title", parsed.title)

                parsed.description?.let {
                    PreviewRow("Description", it)
                }

                parsed.context?.let {
                    PreviewRow("Context", "@$it")
                }

                PreviewRow("Energy", parsed.energy.name)
                PreviewRow("Duration", "${parsed.duration} minutes")
                PreviewRow("Priority", parsed.priority.name)

                parsed.dueDate?.let {
                    val date = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                        .format(java.util.Date(it))
                    PreviewRow("Due", date)
                }

                parsed.containerName?.let {
                    PreviewRow(naming.getContainerName(themeType), it)
                }

                if (parsed.tags.isNotEmpty()) {
                    PreviewRow("Tags", parsed.tags.joinToString(", ") { "#$it" })
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Create ${naming.getQuestName(themeType)}")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PreviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
