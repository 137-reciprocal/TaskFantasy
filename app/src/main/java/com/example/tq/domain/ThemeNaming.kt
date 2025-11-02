package com.example.tq.domain

import com.example.tq.data.model.ThemeType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeNaming @Inject constructor() {

    // Quest terminology - the core task items
    fun getQuestName(themeType: ThemeType, plural: Boolean = false): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> if (plural) "Homework Assignments" else "Homework"
            ThemeType.MIDDLE_EARTH -> if (plural) "Deeds" else "Deed"
            ThemeType.MCU -> if (plural) "Objectives" else "Objective"
            ThemeType.PROFESSIONAL -> if (plural) "Tasks" else "Task"
        }
    }

    // Container terminology - groupings of quests
    fun getContainerName(themeType: ThemeType, plural: Boolean = false): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> if (plural) "Adventures" else "Adventure"
            ThemeType.MIDDLE_EARTH -> if (plural) "Quests" else "Quest"
            ThemeType.MCU -> if (plural) "Missions" else "Mission"
            ThemeType.PROFESSIONAL -> if (plural) "Projects" else "Project"
        }
    }

    // Alternate container name for variety
    fun getSecondaryContainerName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Magical Lessons"
            ThemeType.MIDDLE_EARTH -> "Raids"
            ThemeType.MCU -> "Operations"
            ThemeType.PROFESSIONAL -> "Initiatives"
        }
    }

    // Reward terminology
    fun getRewardName(themeType: ThemeType, plural: Boolean = false): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> if (plural) "Magical Artifacts" else "Magical Artifact"
            ThemeType.MIDDLE_EARTH -> if (plural) "Treasures" else "Treasure"
            ThemeType.MCU -> if (plural) "Tech Upgrades" else "Tech Upgrade"
            ThemeType.PROFESSIONAL -> if (plural) "Perks" else "Perk"
        }
    }

    // XP/Points terminology
    fun getXPName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "House Points"
            ThemeType.MIDDLE_EARTH -> "Renown"
            ThemeType.MCU -> "Hero Points"
            ThemeType.PROFESSIONAL -> "XP"
        }
    }

    // Streak terminology
    fun getStreakName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Study Streak"
            ThemeType.MIDDLE_EARTH -> "Fellowship Days"
            ThemeType.MCU -> "Mission Streak"
            ThemeType.PROFESSIONAL -> "Consistency"
        }
    }

    // Level/rank terminology
    fun getLevelName(themeType: ThemeType, level: Int): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> when {
                level < 2 -> "First Year Student"
                level < 3 -> "Second Year"
                level < 4 -> "Third Year"
                level < 5 -> "Fourth Year"
                level < 6 -> "Fifth Year - O.W.L.s"
                level < 7 -> "Sixth Year"
                level < 8 -> "Seventh Year - N.E.W.T.s"
                level < 10 -> "Prefect"
                level < 15 -> "Head Student"
                else -> "Headmaster (Year $level)"
            }
            ThemeType.MIDDLE_EARTH -> when {
                level < 3 -> "Wanderer"
                level < 5 -> "Adventurer"
                level < 8 -> "Ranger"
                level < 12 -> "Warrior"
                level < 16 -> "Champion"
                level < 20 -> "Hero of Middle-earth"
                else -> "Living Legend (Renown $level)"
            }
            ThemeType.MCU -> when {
                level < 3 -> "Trainee"
                level < 5 -> "Recruit"
                level < 8 -> "Field Agent"
                level < 12 -> "Specialist"
                level < 16 -> "Elite Operative"
                level < 20 -> "Avenger"
                else -> "Director (Level $level)"
            }
            ThemeType.PROFESSIONAL -> "Level $level"
        }
    }

    // Action verbs - for completing quests
    fun getCompleteActionName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Master"
            ThemeType.MIDDLE_EARTH -> "Accomplish"
            ThemeType.MCU -> "Complete"
            ThemeType.PROFESSIONAL -> "Finish"
        }
    }

    // Defer action
    fun getDeferActionName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Postpone to Next Class"
            ThemeType.MIDDLE_EARTH -> "Delay for Later"
            ThemeType.MCU -> "Reschedule Mission"
            ThemeType.PROFESSIONAL -> "Defer"
        }
    }

    // Create action
    fun getCreateActionName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Assign Homework"
            ThemeType.MIDDLE_EARTH -> "Undertake Deed"
            ThemeType.MCU -> "Create Objective"
            ThemeType.PROFESSIONAL -> "Add Task"
        }
    }

    // Completion messages
    fun getCompletionMessage(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Homework mastered! Outstanding work!"
            ThemeType.MIDDLE_EARTH -> "Deed accomplished! The fellowship honors your courage!"
            ThemeType.MCU -> "Objective complete! Excellent work, hero!"
            ThemeType.PROFESSIONAL -> "Task completed successfully!"
        }
    }

    // Streak messages
    fun getStreakMessage(themeType: ThemeType, days: Int): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "$days day study streak! Professor McGonagall is impressed!"
            ThemeType.MIDDLE_EARTH -> "$days days of fellowship! Your companions stand with you!"
            ThemeType.MCU -> "$days mission streak! You're hero material!"
            ThemeType.PROFESSIONAL -> "$days day consistency streak!"
        }
    }

    // Level up messages
    fun getLevelUpMessage(themeType: ThemeType, newLevel: Int): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Welcome to ${getLevelName(themeType, newLevel)}! The Sorting Hat knew you had it in you!"
            ThemeType.MIDDLE_EARTH -> "You have become ${getLevelName(themeType, newLevel)}! Songs will be sung of your deeds!"
            ThemeType.MCU -> "Promoted to ${getLevelName(themeType, newLevel)}! Keep up the heroic work!"
            ThemeType.PROFESSIONAL -> "Level up! You're now ${getLevelName(themeType, newLevel)}."
        }
    }

    // Emergency mode terminology
    fun getEmergencyModeName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Hospital Wing"
            ThemeType.MIDDLE_EARTH -> "Rivendell Rest"
            ThemeType.MCU -> "Sanctuary Protocol"
            ThemeType.PROFESSIONAL -> "Focus Mode"
        }
    }

    // Empty state messages
    fun getEmptyQuestsMessage(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "No homework assigned yet! Your timetable awaits."
            ThemeType.MIDDLE_EARTH -> "No deeds to accomplish yet! Your quest log is clear."
            ThemeType.MCU -> "No active objectives! Ready for your next mission briefing."
            ThemeType.PROFESSIONAL -> "No tasks yet! Start planning your day."
        }
    }

    // Habit terminology
    fun getHabitName(themeType: ThemeType, plural: Boolean = false): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> if (plural) "Daily Practices" else "Daily Practice"
            ThemeType.MIDDLE_EARTH -> if (plural) "Daily Rituals" else "Daily Ritual"
            ThemeType.MCU -> if (plural) "Training Routines" else "Training Routine"
            ThemeType.PROFESSIONAL -> if (plural) "Daily Habits" else "Daily Habit"
        }
    }

    // Character/profile terminology
    fun getCharacterSheetName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Student Record"
            ThemeType.MIDDLE_EARTH -> "Hero's Tale"
            ThemeType.MCU -> "Agent Profile"
            ThemeType.PROFESSIONAL -> "Performance Dashboard"
        }
    }

    // Priority terminology
    fun getPriorityName(themeType: ThemeType, priority: String): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> when (priority.uppercase()) {
                "CRITICAL" -> "Urgent (Dumbledore's Orders)"
                "HIGH" -> "Important (O.W.L. Level)"
                "MEDIUM" -> "Standard Homework"
                "LOW" -> "Optional Reading"
                else -> priority
            }
            ThemeType.MIDDLE_EARTH -> when (priority.uppercase()) {
                "CRITICAL" -> "Perilous"
                "HIGH" -> "Urgent Quest"
                "MEDIUM" -> "Standard Deed"
                "LOW" -> "Minor Task"
                else -> priority
            }
            ThemeType.MCU -> when (priority.uppercase()) {
                "CRITICAL" -> "Code Red"
                "HIGH" -> "High Priority"
                "MEDIUM" -> "Standard Op"
                "LOW" -> "Low Priority"
                else -> priority
            }
            ThemeType.PROFESSIONAL -> priority.uppercase()
        }
    }

    // Energy level terminology
    fun getEnergyName(themeType: ThemeType, energy: String): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> when (energy.uppercase()) {
                "HIGH" -> "Advanced Magic"
                "MEDIUM" -> "Standard Spell"
                "LOW" -> "Basic Charm"
                else -> energy
            }
            ThemeType.MIDDLE_EARTH -> when (energy.uppercase()) {
                "HIGH" -> "Heroic Effort"
                "MEDIUM" -> "Steady Work"
                "LOW" -> "Light Labor"
                else -> energy
            }
            ThemeType.MCU -> when (energy.uppercase()) {
                "HIGH" -> "Full Power"
                "MEDIUM" -> "Standard Effort"
                "LOW" -> "Light Duty"
                else -> energy
            }
            ThemeType.PROFESSIONAL -> when (energy.uppercase()) {
                "HIGH" -> "High Focus"
                "MEDIUM" -> "Medium"
                "LOW" -> "Low Effort"
                else -> energy
            }
        }
    }

    // Celebration titles
    fun getCelebrationTitle(themeType: ThemeType, celebrationType: String): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> when (celebrationType) {
                "LEVEL_UP" -> "Year Complete!"
                "STREAK" -> "Exemplary Student!"
                "FIRST_OF_DAY" -> "Early to Class!"
                "CRITICAL" -> "Extra Credit!"
                else -> "Well Done!"
            }
            ThemeType.MIDDLE_EARTH -> when (celebrationType) {
                "LEVEL_UP" -> "Rank Achieved!"
                "STREAK" -> "Steadfast Companion!"
                "FIRST_OF_DAY" -> "Dawn Brings Victory!"
                "CRITICAL" -> "Heroic Deed!"
                else -> "Victory!"
            }
            ThemeType.MCU -> when (celebrationType) {
                "LEVEL_UP" -> "Rank Up!"
                "STREAK" -> "On a Roll!"
                "FIRST_OF_DAY" -> "Mission Start!"
                "CRITICAL" -> "Critical Success!"
                else -> "Objective Complete!"
            }
            ThemeType.PROFESSIONAL -> when (celebrationType) {
                "LEVEL_UP" -> "Level Up!"
                "STREAK" -> "Streak Milestone!"
                "FIRST_OF_DAY" -> "First Task Done!"
                "CRITICAL" -> "High Priority Complete!"
                else -> "Task Complete!"
            }
        }
    }

    // Dashboard greeting
    fun getDashboardGreeting(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Welcome to Hogwarts"
            ThemeType.MIDDLE_EARTH -> "Welcome, Adventurer"
            ThemeType.MCU -> "Mission Control"
            ThemeType.PROFESSIONAL -> "Dashboard"
        }
    }

    // Create quest button text
    fun getCreateButtonText(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Assign New Homework"
            ThemeType.MIDDLE_EARTH -> "Undertake New Deed"
            ThemeType.MCU -> "New Objective"
            ThemeType.PROFESSIONAL -> "New Task"
        }
    }

    // Today's section name
    fun getTodaysSectionName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Today's Classes"
            ThemeType.MIDDLE_EARTH -> "Today's Endeavors"
            ThemeType.MCU -> "Active Objectives"
            ThemeType.PROFESSIONAL -> "Today's Tasks"
        }
    }

    // All section name
    fun getAllSectionName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "All Homework"
            ThemeType.MIDDLE_EARTH -> "All Deeds"
            ThemeType.MCU -> "All Objectives"
            ThemeType.PROFESSIONAL -> "All Tasks"
        }
    }

    // Overdue terminology
    fun getOverdueName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Past Deadline"
            ThemeType.MIDDLE_EARTH -> "Urgent"
            ThemeType.MCU -> "Overdue"
            ThemeType.PROFESSIONAL -> "Overdue"
        }
    }

    // Active terminology
    fun getActiveName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Current"
            ThemeType.MIDDLE_EARTH -> "Active"
            ThemeType.MCU -> "Active"
            ThemeType.PROFESSIONAL -> "Active"
        }
    }

    // Duration terminology
    fun getDurationName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Time Required"
            ThemeType.MIDDLE_EARTH -> "Duration"
            ThemeType.MCU -> "Estimated Time"
            ThemeType.PROFESSIONAL -> "Duration"
        }
    }

    // Progress terminology
    fun getProgressName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Academic Progress"
            ThemeType.MIDDLE_EARTH -> "Journey Progress"
            ThemeType.MCU -> "Mission Status"
            ThemeType.PROFESSIONAL -> "Progress"
        }
    }

    // Start action
    fun getStartActionName(themeType: ThemeType): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> "Begin Studying"
            ThemeType.MIDDLE_EARTH -> "Embark on Deed"
            ThemeType.MCU -> "Start Mission"
            ThemeType.PROFESSIONAL -> "Start Task"
        }
    }

    // Difficulty terminology
    fun getDifficultyName(themeType: ThemeType, difficulty: String): String {
        return when (themeType) {
            ThemeType.HOGWARTS -> when (difficulty.uppercase()) {
                "EASY" -> "First Year Level"
                "MEDIUM" -> "O.W.L. Standard"
                "HARD" -> "N.E.W.T. Level"
                "LEGENDARY" -> "Forbidden Section"
                else -> difficulty
            }
            ThemeType.MIDDLE_EARTH -> when (difficulty.uppercase()) {
                "EASY" -> "Simple Journey"
                "MEDIUM" -> "Challenging Quest"
                "HARD" -> "Perilous Adventure"
                "LEGENDARY" -> "Epic Saga"
                else -> difficulty
            }
            ThemeType.MCU -> when (difficulty.uppercase()) {
                "EASY" -> "Routine Op"
                "MEDIUM" -> "Standard Mission"
                "HARD" -> "High-Risk Op"
                "LEGENDARY" -> "Avengers-Level"
                else -> difficulty
            }
            ThemeType.PROFESSIONAL -> difficulty.replaceFirstChar { it.uppercase() }
        }
    }
}

