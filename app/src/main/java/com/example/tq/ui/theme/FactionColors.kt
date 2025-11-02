package com.example.tq.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Hogwarts House-Specific Colors

fun gryffindorLightScheme() = lightColorScheme(
    primary = Color(0xFF740001),        // Gryffindor Red
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF5F5DC), // Parchment
    onPrimaryContainer = Color(0xFF740001),

    secondary = Color(0xFFD3A625),      // Gold
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFFFD700),
    onSecondaryContainer = Color.Black,

    tertiary = Color(0xFFCD7F32),       // Bronze accent
    onTertiary = Color.White,

    background = Color(0xFFFFFBF0),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF5F5DC),
    onSurfaceVariant = Color(0xFF4A3728),

    error = Color(0xFF740001),
    onError = Color.White
)

fun gryffindorDarkScheme() = darkColorScheme(
    primary = Color(0xFF740001),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A0E1F),
    onPrimaryContainer = Color(0xFFD3A625),

    secondary = Color(0xFFD3A625),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF4A3728),
    onSecondaryContainer = Color(0xFFD3A625),

    tertiary = Color(0xFFCD7F32),
    onTertiary = Color.White,

    background = Color(0xFF0D0D0D),
    onBackground = Color(0xFFF5F5DC),
    surface = Color(0xFF1A0E1F),
    onSurface = Color(0xFFF5F5DC),
    surfaceVariant = Color(0xFF2A1A2E),
    onSurfaceVariant = Color(0xFFAAAAAA),

    error = Color(0xFF740001),
    onError = Color.White
)

fun slytherinLightScheme() = lightColorScheme(
    primary = Color(0xFF2A623D),        // Slytherin Green
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF5F5DC),
    onPrimaryContainer = Color(0xFF2A623D),

    secondary = Color(0xFFAAAAAA),      // Silver
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFC0C0C0),
    onSecondaryContainer = Color.Black,

    tertiary = Color(0xFF1C1C1C),       // Black accent
    onTertiary = Color.White,

    background = Color(0xFFF0F0F0),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE8E8E8),
    onSurfaceVariant = Color(0xFF2A623D),

    error = Color(0xFF8B0000),
    onError = Color.White
)

fun slytherinDarkScheme() = darkColorScheme(
    primary = Color(0xFF2A623D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0D1F0D),
    onPrimaryContainer = Color(0xFFAAAAAA),

    secondary = Color(0xFFAAAAAA),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1C1C1C),
    onSecondaryContainer = Color(0xFFAAAAAA),

    tertiary = Color(0xFF5E8C61),
    onTertiary = Color.White,

    background = Color(0xFF0A0A0A),
    onBackground = Color(0xFFE8E8E8),
    surface = Color(0xFF0D1F0D),
    onSurface = Color(0xFFAAAAAA),
    surfaceVariant = Color(0xFF1A2A1A),
    onSurfaceVariant = Color(0xFFC0C0C0),

    error = Color(0xFF8B0000),
    onError = Color.White
)

fun ravenclawLightScheme() = lightColorScheme(
    primary = Color(0xFF0E1A40),        // Ravenclaw Blue
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF5F5DC),
    onPrimaryContainer = Color(0xFF0E1A40),

    secondary = Color(0xFFCD7F32),      // Bronze
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8C090),
    onSecondaryContainer = Color.Black,

    tertiary = Color(0xFF4A7BA7),       // Lighter blue accent
    onTertiary = Color.White,

    background = Color(0xFFF8F8FF),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE0E8F8),
    onSurfaceVariant = Color(0xFF0E1A40),

    error = Color(0xFF8B0000),
    onError = Color.White
)

fun ravenclawDarkScheme() = darkColorScheme(
    primary = Color(0xFF4A7BA7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0E1A40),
    onPrimaryContainer = Color(0xFFCD7F32),

    secondary = Color(0xFFCD7F32),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF2A3A50),
    onSecondaryContainer = Color(0xFFCD7F32),

    tertiary = Color(0xFF6A9BD7),
    onTertiary = Color.White,

    background = Color(0xFF0A0A1A),
    onBackground = Color(0xFFE8E8F8),
    surface = Color(0xFF0E1A40),
    onSurface = Color(0xFFE8E8F8),
    surfaceVariant = Color(0xFF1A2A50),
    onSurfaceVariant = Color(0xFFCD7F32),

    error = Color(0xFF8B0000),
    onError = Color.White
)

fun hufflepuffLightScheme() = lightColorScheme(
    primary = Color(0xFFF0C75E),        // Hufflepuff Yellow
    onPrimary = Color.Black,
    primaryContainer = Color(0xFFFFF8E1),
    onPrimaryContainer = Color.Black,

    secondary = Color(0xFF000000),      // Black
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A4A4A),
    onSecondaryContainer = Color.White,

    tertiary = Color(0xFF6B4423),       // Earth brown accent
    onTertiary = Color.White,

    background = Color(0xFFFFFBF0),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFFFF8E1),
    onSurfaceVariant = Color.Black,

    error = Color(0xFF8B0000),
    onError = Color.White
)

fun hufflepuffDarkScheme() = darkColorScheme(
    primary = Color(0xFFF0C75E),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3A3A00),
    onPrimaryContainer = Color(0xFFF0C75E),

    secondary = Color(0xFF000000),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF6B6B6B),
    onSecondaryContainer = Color(0xFFF0C75E),

    tertiary = Color(0xFF8B6423),
    onTertiary = Color.White,

    background = Color(0xFF1A1A00),
    onBackground = Color(0xFFFFF8E1),
    surface = Color(0xFF2A2A00),
    onSurface = Color(0xFFFFF8E1),
    surfaceVariant = Color(0xFF3A3A00),
    onSurfaceVariant = Color(0xFFF0C75E),

    error = Color(0xFF8B0000),
    onError = Color.White
)

// Middle Earth Faction Colors

fun hobbitColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFF567D46),  // Shire green
    secondary = Color(0xFF6B4423), // Earth brown
    tertiary = Color(0xFF228B22),  // Forest green
    background = Color(0xFF1C1C1C),
    surface = Color(0xFF2A2A1C)
) else lightColorScheme(
    primary = Color(0xFF567D46),
    secondary = Color(0xFF6B4423),
    tertiary = Color(0xFF228B22),
    background = Color(0xFFFAF0E6),
    surface = Color(0xFFFFFFF0)
)

fun elfColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFF4A7BA7),  // Elven blue
    secondary = Color(0xFFD3D3D3), // Mithril silver
    tertiary = Color(0xFF87CEEB),  // Sky blue
    background = Color(0xFF0A0A1A),
    surface = Color(0xFF1A1A2A)
) else lightColorScheme(
    primary = Color(0xFF4A7BA7),
    secondary = Color(0xFFD3D3D3),
    tertiary = Color(0xFF87CEEB),
    background = Color(0xFFF8F8FF),
    surface = Color(0xFFFFFFFF)
)

fun dwarfColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFFB8860B),  // Dwarven gold
    secondary = Color(0xFF696969), // Stone grey
    tertiary = Color(0xFFCD7F32),  // Bronze
    background = Color(0xFF1A0A00),
    surface = Color(0xFF2A1A10)
) else lightColorScheme(
    primary = Color(0xFFB8860B),
    secondary = Color(0xFF696969),
    tertiary = Color(0xFFCD7F32),
    background = Color(0xFFFAF0E6),
    surface = Color(0xFFF5F5F5)
)

fun wizardColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFFD3D3D3),  // Silver/white
    secondary = Color(0xFF4169E1), // Royal blue
    tertiary = Color(0xFFB0C4DE),  // Light steel blue
    background = Color(0xFF0A0A0A),
    surface = Color(0xFF1A1A1A)
) else lightColorScheme(
    primary = Color(0xFF808080),
    secondary = Color(0xFF4169E1),
    tertiary = Color(0xFFB0C4DE),
    background = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF)
)

// MCU Faction Colors

fun avengerColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFFDC143C),  // Iron Man red
    secondary = Color(0xFFFFD700), // Gold
    tertiary = Color(0xFF00B0FF),  // Arc reactor blue
    background = Color(0xFF0A0A0A),
    surface = Color(0xFF1A1A2E)
) else lightColorScheme(
    primary = Color(0xFFDC143C),
    secondary = Color(0xFFFFD700),
    tertiary = Color(0xFF00B0FF),
    background = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF)
)

fun guardianColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFF9370DB),  // Vibranium purple
    secondary = Color(0xFFFF6B35), // Cosmic orange
    tertiary = Color(0xFF00A86B),  // Green
    background = Color(0xFF0A0A0A),
    surface = Color(0xFF1A0A2A)
) else lightColorScheme(
    primary = Color(0xFF9370DB),
    secondary = Color(0xFFFF6B35),
    tertiary = Color(0xFF00A86B),
    background = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF)
)

fun defenderColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFFFFD700),  // Gold/yellow
    secondary = Color(0xFFDC143C), // Red
    tertiary = Color(0xFF4169E1),  // Blue
    background = Color(0xFF0A0A0A),
    surface = Color(0xFF1A1A1A)
) else lightColorScheme(
    primary = Color(0xFFFFD700),
    secondary = Color(0xFFDC143C),
    tertiary = Color(0xFF4169E1),
    background = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF)
)

fun agentColorScheme(isDark: Boolean) = if (isDark) darkColorScheme(
    primary = Color(0xFF000000),  // Black/tactical
    secondary = Color(0xFF003DA5), // Shield blue
    tertiary = Color(0xFFC0C0C0),  // Silver
    background = Color(0xFF000000),
    surface = Color(0xFF1A1A1A)
) else lightColorScheme(
    primary = Color(0xFF000000),
    secondary = Color(0xFF003DA5),
    tertiary = Color(0xFFC0C0C0),
    background = Color(0xFFF0F0F0),
    surface = Color(0xFFFFFFFF)
)
