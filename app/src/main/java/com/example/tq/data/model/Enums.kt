package com.example.tq.data.model

enum class ThemeType {
    HOGWARTS,
    MIDDLE_EARTH,
    MCU,
    PROFESSIONAL
}

enum class ColorMode {
    LIGHT,
    DARK,
    SYSTEM
}

enum class ColorIntensity {
    PASTEL,
    NORMAL,
    VIBRANT
}

enum class Priority {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW
}

enum class EnergyLevel {
    HIGH,
    MEDIUM,
    LOW
}

enum class QuestStatus {
    ACTIVE,
    COMPLETED,
    DEFERRED,
    CANCELLED
}

enum class TimeOfDay {
    MORNING,
    AFTERNOON,
    EVENING,
    ANY
}

enum class RewardType {
    COSMETIC,
    FUNCTIONAL,
    PERMISSION
}

enum class MoodOption {
    OVERWHELMED,
    ANXIOUS,
    TIRED,
    UNFOCUSED,
    FRUSTRATED,
    PARALYZED
}

enum class DensityMode {
    COMPACT,
    COMFORTABLE,
    SPACIOUS
}

enum class QuestFilter {
    ALL,
    TODAY,
    HIGH_PRIORITY,
    LOW_ENERGY,
    OVERDUE
}
