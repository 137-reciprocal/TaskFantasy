package com.example.tq.data.local

import androidx.room.TypeConverter
import com.example.tq.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    // Theme Type
    @TypeConverter
    fun fromThemeType(value: ThemeType): String = value.name

    @TypeConverter
    fun toThemeType(value: String): ThemeType = ThemeType.valueOf(value)

    // Color Mode
    @TypeConverter
    fun fromColorMode(value: ColorMode): String = value.name

    @TypeConverter
    fun toColorMode(value: String): ColorMode = ColorMode.valueOf(value)

    // Color Intensity
    @TypeConverter
    fun fromColorIntensity(value: ColorIntensity): String = value.name

    @TypeConverter
    fun toColorIntensity(value: String): ColorIntensity = ColorIntensity.valueOf(value)

    // Priority
    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)

    // Energy Level
    @TypeConverter
    fun fromEnergyLevel(value: EnergyLevel): String = value.name

    @TypeConverter
    fun toEnergyLevel(value: String): EnergyLevel = EnergyLevel.valueOf(value)

    // Quest Status
    @TypeConverter
    fun fromQuestStatus(value: QuestStatus): String = value.name

    @TypeConverter
    fun toQuestStatus(value: String): QuestStatus = QuestStatus.valueOf(value)

    // Time Of Day
    @TypeConverter
    fun fromTimeOfDay(value: TimeOfDay): String = value.name

    @TypeConverter
    fun toTimeOfDay(value: String): TimeOfDay = TimeOfDay.valueOf(value)

    // Reward Type
    @TypeConverter
    fun fromRewardType(value: RewardType): String = value.name

    @TypeConverter
    fun toRewardType(value: String): RewardType = RewardType.valueOf(value)

    // Mood Option
    @TypeConverter
    fun fromMoodOption(value: MoodOption): String = value.name

    @TypeConverter
    fun toMoodOption(value: String): MoodOption = MoodOption.valueOf(value)

    // String List (for arrays)
    @TypeConverter
    fun fromStringList(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type)
    }

    // Long List (for dates)
    @TypeConverter
    fun fromLongList(value: List<Long>): String = gson.toJson(value)

    @TypeConverter
    fun toLongList(value: String): List<Long> {
        val type = object : TypeToken<List<Long>>() {}.type
        return gson.fromJson(value, type)
    }

    // Map<String, Any> for JSON objects
    @TypeConverter
    fun fromMap(value: Map<String, Any>): String = gson.toJson(value)

    @TypeConverter
    fun toMap(value: String): Map<String, Any> {
        val type = object : TypeToken<Map<String, Any>>() {}.type
        return gson.fromJson(value, type) ?: emptyMap()
    }
}
