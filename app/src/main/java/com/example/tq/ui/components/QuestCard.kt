package com.example.tq.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.ui.theme.SemanticColors
import kotlin.math.roundToInt

@Composable
fun QuestCard(
    quest: Quest,
    onComplete: () -> Unit,
    onDefer: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(targetValue = offsetX, label = "swipe")

    val swipeThreshold = 150f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        // Background actions
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left action - Defer
            if (offsetX < -swipeThreshold / 2) {
                Icon(
                    imageVector = Icons.Default.WatchLater,
                    contentDescription = "Defer",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Right action - Complete
            if (offsetX > swipeThreshold / 2) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Complete",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Main card
        Card(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                offsetX > swipeThreshold -> {
                                    onComplete()
                                    offsetX = 0f
                                }
                                offsetX < -swipeThreshold -> {
                                    onDefer()
                                    offsetX = 0f
                                }
                                else -> {
                                    offsetX = 0f
                                }
                            }
                        },
                        onDragCancel = {
                            offsetX = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            offsetX = (offsetX + dragAmount).coerceIn(-300f, 300f)
                        }
                    )
                },
            onClick = onClick,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority indicator
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(getPriorityColor(quest.priority))
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Quest info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = quest.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Energy indicator
                        EnergyChip(energyLevel = quest.energyRequired)

                        // Duration
                        Text(
                            text = "${quest.estimatedDuration} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // XP
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "XP",
                                modifier = Modifier.size(14.dp),
                                tint = SemanticColors.ExperienceGained
                            )
                            Text(
                                text = "${quest.xpReward}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SemanticColors.ExperienceGained
                            )
                        }
                    }
                }

                // Deferred count if any
                if (quest.timesDeferred > 0) {
                    Badge {
                        Text(text = "${quest.timesDeferred}")
                    }
                }
            }
        }
    }
}

@Composable
fun EnergyChip(energyLevel: EnergyLevel) {
    val (color, text) = when (energyLevel) {
        EnergyLevel.HIGH -> SemanticColors.EnergyHigh to "High"
        EnergyLevel.MEDIUM -> SemanticColors.EnergyMedium to "Med"
        EnergyLevel.LOW -> SemanticColors.EnergyLow to "Low"
    }

    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun getPriorityColor(priority: Priority): androidx.compose.ui.graphics.Color {
    return when (priority) {
        Priority.CRITICAL -> SemanticColors.QuestUrgent
        Priority.HIGH -> SemanticColors.QuestHigh
        Priority.MEDIUM -> SemanticColors.QuestMedium
        Priority.LOW -> SemanticColors.QuestLow
    }
}
