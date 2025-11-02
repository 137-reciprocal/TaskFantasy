package com.example.tq.domain

import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DateParser @Inject constructor() {

    /**
     * Parse natural language and relative dates
     * Examples:
     * - "tomorrow" → next day
     * - "monday", "friday" → next occurrence
     * - "+2d", "+1w" → relative days/weeks
     * - "today", "tonight" → today
     * - "next week", "next month"
     */
    fun parseDate(dateString: String): Long? {
        val normalized = dateString.trim().lowercase()

        return when {
            // Today
            normalized == "today" || normalized == "tonight" -> {
                Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // Tomorrow
            normalized == "tomorrow" || normalized == "tmrw" || normalized == "tom" -> {
                Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // Relative days: +2d, +5d
            normalized.matches(Regex("\\+\\d+d")) -> {
                val days = normalized.removePrefix("+").removeSuffix("d").toIntOrNull() ?: return null
                Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, days)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // Relative weeks: +1w, +2w
            normalized.matches(Regex("\\+\\d+w")) -> {
                val weeks = normalized.removePrefix("+").removeSuffix("w").toIntOrNull() ?: return null
                Calendar.getInstance().apply {
                    add(Calendar.WEEK_OF_YEAR, weeks)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // Relative months: +1m, +2m
            normalized.matches(Regex("\\+\\d+m")) && !normalized.contains("min") -> {
                val months = normalized.removePrefix("+").removeSuffix("m").toIntOrNull() ?: return null
                Calendar.getInstance().apply {
                    add(Calendar.MONTH, months)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // Days of week
            normalized == "monday" || normalized == "mon" -> getNextDayOfWeek(Calendar.MONDAY)
            normalized == "tuesday" || normalized == "tue" || normalized == "tues" -> getNextDayOfWeek(Calendar.TUESDAY)
            normalized == "wednesday" || normalized == "wed" -> getNextDayOfWeek(Calendar.WEDNESDAY)
            normalized == "thursday" || normalized == "thu" || normalized == "thurs" -> getNextDayOfWeek(Calendar.THURSDAY)
            normalized == "friday" || normalized == "fri" -> getNextDayOfWeek(Calendar.FRIDAY)
            normalized == "saturday" || normalized == "sat" -> getNextDayOfWeek(Calendar.SATURDAY)
            normalized == "sunday" || normalized == "sun" -> getNextDayOfWeek(Calendar.SUNDAY)

            // Next week/month
            normalized == "next week" || normalized == "nextweek" -> {
                Calendar.getInstance().apply {
                    add(Calendar.WEEK_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            normalized == "next month" || normalized == "nextmonth" -> {
                Calendar.getInstance().apply {
                    add(Calendar.MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // End of week
            normalized == "eow" || normalized == "end of week" -> {
                Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY)
                    if (timeInMillis < System.currentTimeMillis()) {
                        add(Calendar.WEEK_OF_YEAR, 1)
                    }
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            // End of month
            normalized == "eom" || normalized == "end of month" -> {
                Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                }.timeInMillis
            }

            else -> null
        }
    }

    private fun getNextDayOfWeek(dayOfWeek: Int): Long {
        return Calendar.getInstance().apply {
            var daysToAdd = (dayOfWeek - get(Calendar.DAY_OF_WEEK) + 7) % 7
            if (daysToAdd == 0) daysToAdd = 7 // Next week if it's today
            add(Calendar.DAY_OF_YEAR, daysToAdd)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
        }.timeInMillis
    }
}
