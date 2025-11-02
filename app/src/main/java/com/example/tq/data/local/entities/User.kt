package com.example.tq.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tq.data.model.ColorIntensity
import com.example.tq.data.model.ColorMode
import com.example.tq.data.model.ThemeType
import java.util.UUID

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val username: String,
    val email: String,
    val createdAt: Long = System.currentTimeMillis(),
    val themePreference: ThemeType = ThemeType.HOGWARTS,
    val colorMode: ColorMode = ColorMode.SYSTEM,
    val colorIntensity: ColorIntensity = ColorIntensity.NORMAL,
    val densityPreference: String = "{}",  // JSON map of screen -> DensityMode
    val onboardingCompleted: Boolean = false,
    val faction: String? = null,  // Gryffindor, Hobbit, Avenger, etc.
    val animationDuration: Int = 300,  // milliseconds, 0-500
    val quickEntryPreview: Boolean = true,  // Show preview before creating from quick entry
    val defaultEntryMode: String = "full"  // "quick" or "full"
)
