package com.example.tq.domain

import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import javax.inject.Inject
import javax.inject.Singleton

data class ParsedQuest(
    val title: String,
    val description: String? = null,
    val context: String? = null,
    val energy: EnergyLevel = EnergyLevel.MEDIUM,
    val duration: Int = 30,
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val containerName: String? = null,
    val tags: List<String> = emptyList()
)

@Singleton
class QuickTextParser @Inject constructor(
    private val dateParser: DateParser
) {

    /**
     * Parse quick text format:
     * "Pick flowers @home En:L T:60m P:M due:tomorrow project:Garden #chores"
     *
     * Supported syntax:
     * - @context → @home, @work, @errands, @school, @gym
     * - En:X → En:H/M/L (energy level)
     * - T:XXm/h → T:30m, T:1h, T:90m (duration)
     * - P:X → P:C/H/M/L (priority)
     * - due:date → due:tomorrow, due:+2d, due:monday
     * - deadline:date → same as due
     * - project:name → container name
     * - adventure:/mission:/quest: → theme-specific containers
     * - desc:text → description
     * - #tag → tags
     * - !, !!, !!! → priority markers (high, critical, critical)
     */
    fun parse(input: String): ParsedQuest {
        var title = input
        var description: String? = null
        var context: String? = null
        var energy = EnergyLevel.MEDIUM
        var duration = 30
        var priority = Priority.MEDIUM
        var dueDate: Long? = null
        var containerName: String? = null
        val tags = mutableListOf<String>()

        // Extract priority from exclamation marks first
        val exclamationCount = input.count { it == '!' }
        if (exclamationCount > 0) {
            priority = when {
                exclamationCount >= 3 -> Priority.CRITICAL
                exclamationCount >= 2 -> Priority.CRITICAL
                else -> Priority.HIGH
            }
            title = title.replace("!", "").trim()
        }

        // Extract tags (#hashtags)
        val hashtagPattern = Regex("#\\w+")
        hashtagPattern.findAll(input).forEach { match ->
            tags.add(match.value.removePrefix("#"))
            title = title.replace(match.value, "").trim()
        }

        // Extract @context
        val contextPattern = Regex("@(\\w+)")
        contextPattern.find(input)?.let { match ->
            context = match.groupValues[1]
            title = title.replace(match.value, "").trim()
        }

        // Extract En:X (energy)
        val energyPattern = Regex("(?i)en:([hlm])")
        energyPattern.find(input)?.let { match ->
            energy = when (match.groupValues[1].lowercase()) {
                "h" -> EnergyLevel.HIGH
                "l" -> EnergyLevel.LOW
                else -> EnergyLevel.MEDIUM
            }
            title = title.replace(match.value, "", ignoreCase = true).trim()
        }

        // Extract T:XXm/h (duration)
        val durationPattern = Regex("(?i)t:(\\d+)([mh]?)")
        durationPattern.find(input)?.let { match ->
            val value = match.groupValues[1].toIntOrNull() ?: 30
            val unit = match.groupValues[2].lowercase()

            duration = when (unit) {
                "h" -> value * 60  // hours to minutes
                "m", "" -> value   // already minutes
                else -> value
            }
            title = title.replace(match.value, "", ignoreCase = true).trim()
        }

        // Extract P:X (priority)
        val priorityPattern = Regex("(?i)p:([chmltarget])")
        priorityPattern.find(input)?.let { match ->
            priority = when (match.groupValues[1].lowercase()) {
                "c" -> Priority.CRITICAL
                "h" -> Priority.HIGH
                "m" -> Priority.MEDIUM
                "l" -> Priority.LOW
                else -> Priority.MEDIUM
            }
            title = title.replace(match.value, "", ignoreCase = true).trim()
        }

        // Extract due: or deadline:
        val dueDatePattern = Regex("(?i)(?:due|deadline):(\\S+)")
        dueDatePattern.find(input)?.let { match ->
            val dateString = match.groupValues[1]
            dueDate = dateParser.parseDate(dateString)
            title = title.replace(match.value, "", ignoreCase = true).trim()
        }

        // Extract project:/adventure:/mission:/quest:/proj:
        val projectPattern = Regex("(?i)(?:project|adventure|mission|quest|raid|proj):(\\S+)")
        projectPattern.find(input)?.let { match ->
            containerName = match.groupValues[1].replace("_", " ")
            title = title.replace(match.value, "", ignoreCase = true).trim()
        }

        // Extract desc: (description)
        val descPattern = Regex("(?i)desc:([^@#]+?)(?=\\s+(?:@|en:|t:|p:|due:|project:|#|$))")
        descPattern.find(input)?.let { match ->
            description = match.groupValues[1].trim()
            title = title.replace(match.value, "", ignoreCase = true).trim()
        }

        // Clean up title - remove extra spaces
        title = title.replace(Regex("\\s+"), " ").trim()

        return ParsedQuest(
            title = title,
            description = description,
            context = context,
            energy = energy,
            duration = duration,
            priority = priority,
            dueDate = dueDate,
            containerName = containerName,
            tags = tags
        )
    }

    /**
     * Generate example syntax based on theme
     */
    fun getExampleSyntax(themeType: com.example.tq.data.model.ThemeType): List<String> {
        return when (themeType) {
            com.example.tq.data.model.ThemeType.HOGWARTS -> listOf(
                "Potions essay @school En:H T:60m P:H due:friday",
                "Practice Patronus charm En:M T:30m adventure:Defense",
                "Read Chapter 5 @library En:L T:45m due:tomorrow",
                "Study for O.W.L.s!! T:2h due:+3d"
            )
            com.example.tq.data.model.ThemeType.MIDDLE_EARTH -> listOf(
                "Defend the Shire @home En:H T:90m P:C due:today",
                "Journey to Rivendell En:M T:120m quest:Fellowship",
                "Forge Anduril @workshop En:H T:3h due:+2d",
                "Gather provisions!! T:45m due:tomorrow"
            )
            com.example.tq.data.model.ThemeType.MCU -> listOf(
                "Infiltrate HYDRA base @field En:H T:90m P:C due:asap",
                "Repair suit systems @lab En:M T:60m mission:IronMan",
                "Train new recruits En:L T:45m due:friday",
                "Secure perimeter!! T:30m due:today"
            )
            com.example.tq.data.model.ThemeType.PROFESSIONAL -> listOf(
                "Finish quarterly report @office En:H T:120m P:H due:friday",
                "Team meeting prep En:L T:30m project:Q4Launch",
                "Review code changes @home En:M T:45m due:tomorrow",
                "Send client email! T:15m due:today"
            )
        }
    }

    /**
     * Get syntax help text
     */
    fun getSyntaxHelp(): String {
        return """
            Quick Entry Syntax:

            Just type naturally, add codes where useful!

            @context → Location (home, work, school, gym, errands)
            En:H/M/L → Energy (High, Medium, Low)
            T:30m or T:1h → Time (minutes or hours)
            P:C/H/M/L → Priority (Critical, High, Medium, Low)
            ! or !! or !!! → Quick priority (high, critical)

            due:tomorrow → Due date
            due:+2d → 2 days from now
            due:monday → Next Monday
            due:eow → End of week

            project:Name → Assign to container
            adventure:, mission:, quest: → Also works!

            desc:Details here → Add description
            #tag → Add tags

            Examples:
            "Buy milk @store En:L T:15m due:today"
            "Call doctor! T:10m due:tomorrow"
            "Finish report @work En:H T:2h P:H due:friday project:Q4"
        """.trimIndent()
    }
}
