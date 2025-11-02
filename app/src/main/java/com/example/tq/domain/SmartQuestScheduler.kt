package com.example.tq.domain

import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

data class ScheduledQuest(
    val quest: Quest,
    val recommendedTime: String, // "morning", "afternoon", "evening"
    val reason: String
)

@Singleton
class SmartQuestScheduler @Inject constructor() {

    fun suggestOptimalSchedule(
        quests: List<Quest>,
        currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): List<ScheduledQuest> {
        val timeOfDay = when (currentHour) {
            in 5..11 -> "morning"
            in 12..17 -> "afternoon"
            else -> "evening"
        }

        // Separate quests by characteristics
        val critical = quests.filter { it.priority == Priority.CRITICAL }
        val highEnergy = quests.filter { it.energyRequired == EnergyLevel.HIGH }
        val lowEnergy = quests.filter { it.energyRequired == EnergyLevel.LOW }
        val overdue = quests.filter { it.dueDate != null && it.dueDate < System.currentTimeMillis() }

        val scheduled = mutableListOf<ScheduledQuest>()

        // Critical quests first
        critical.forEach { quest ->
            scheduled.add(
                ScheduledQuest(
                    quest = quest,
                    recommendedTime = "now",
                    reason = "Critical priority - tackle this first"
                )
            )
        }

        // Overdue quests (if not already in critical)
        overdue.filter { it !in critical }.forEach { quest ->
            scheduled.add(
                ScheduledQuest(
                    quest = quest,
                    recommendedTime = "now",
                    reason = "Overdue - best to handle soon"
                )
            )
        }

        // High energy tasks in morning
        if (timeOfDay == "morning") {
            highEnergy.filter { it !in scheduled.map { s -> s.quest } }.forEach { quest ->
                scheduled.add(
                    ScheduledQuest(
                        quest = quest,
                        recommendedTime = "morning",
                        reason = "High energy task - best done in the morning"
                    )
                )
            }
        }

        // Low energy tasks for evening or when tired
        if (timeOfDay == "evening") {
            lowEnergy.filter { it !in scheduled.map { s -> s.quest } }.forEach { quest ->
                scheduled.add(
                    ScheduledQuest(
                        quest = quest,
                        recommendedTime = "evening",
                        reason = "Low energy task - perfect for winding down"
                    )
                )
            }
        }

        // Schedule remaining high-priority tasks
        quests.filter { it.priority == Priority.HIGH && it !in scheduled.map { s -> s.quest } }
            .forEach { quest ->
                scheduled.add(
                    ScheduledQuest(
                        quest = quest,
                        recommendedTime = timeOfDay,
                        reason = "High priority - worth focusing on"
                    )
                )
            }

        // Fill in remaining tasks
        quests.filter { it !in scheduled.map { s -> s.quest } }
            .sortedWith(compareByDescending<Quest> { it.priority }.thenBy { it.estimatedDuration })
            .forEach { quest ->
                val recommendedTime = when (quest.energyRequired) {
                    EnergyLevel.HIGH -> "morning"
                    EnergyLevel.MEDIUM -> "afternoon"
                    EnergyLevel.LOW -> "evening"
                }

                scheduled.add(
                    ScheduledQuest(
                        quest = quest,
                        recommendedTime = recommendedTime,
                        reason = "Scheduled based on energy level and priority"
                    )
                )
            }

        return scheduled
    }

    fun suggestNextQuest(
        quests: List<Quest>,
        currentEnergyLevel: EnergyLevel
    ): Quest? {
        // Filter quests that match current energy level
        val matchingEnergy = quests.filter { it.energyRequired == currentEnergyLevel }

        return when {
            // Prioritize critical tasks
            matchingEnergy.any { it.priority == Priority.CRITICAL } ->
                matchingEnergy.first { it.priority == Priority.CRITICAL }

            // Then overdue tasks
            matchingEnergy.any { it.dueDate != null && it.dueDate < System.currentTimeMillis() } ->
                matchingEnergy.first { it.dueDate != null && it.dueDate < System.currentTimeMillis() }

            // Then high priority
            matchingEnergy.any { it.priority == Priority.HIGH } ->
                matchingEnergy.first { it.priority == Priority.HIGH }

            // Otherwise, shortest task
            matchingEnergy.isNotEmpty() ->
                matchingEnergy.minByOrNull { it.estimatedDuration }

            // If no matching energy, suggest easiest task
            else -> quests.minByOrNull { it.estimatedDuration }
        }
    }

    fun breakDownOverwhelmingQuest(quest: Quest): List<Quest> {
        // Suggest breaking down large quests (>60 minutes) into smaller subtasks
        if (quest.estimatedDuration <= 60) return listOf(quest)

        val numSubtasks = (quest.estimatedDuration / 30).coerceIn(2, 5)
        val subtaskDuration = quest.estimatedDuration / numSubtasks

        return (1..numSubtasks).map { index ->
            Quest(
                userId = quest.userId,
                title = "${quest.title} - Part $index",
                description = quest.description,
                priority = quest.priority,
                energyRequired = quest.energyRequired,
                estimatedDuration = subtaskDuration,
                dueDate = quest.dueDate,
                xpReward = quest.xpReward / numSubtasks,
                context = quest.context,
                parentQuestId = quest.id
            )
        }
    }
}
