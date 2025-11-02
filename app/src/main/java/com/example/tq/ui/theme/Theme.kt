package com.example.tq.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.tq.data.model.ColorIntensity
import com.example.tq.data.model.ColorMode
import com.example.tq.data.model.ThemeType

@Composable
fun HogwartsTaskManagerTheme(
    themeType: ThemeType = ThemeType.HOGWARTS,
    colorMode: ColorMode = ColorMode.SYSTEM,
    colorIntensity: ColorIntensity = ColorIntensity.NORMAL,
    faction: String? = null,  // User's selected faction
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (colorMode) {
        ColorMode.LIGHT -> false
        ColorMode.DARK -> true
        ColorMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = getColorScheme(themeType, useDarkTheme, colorIntensity, faction)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private fun getColorScheme(
    themeType: ThemeType,
    darkTheme: Boolean,
    intensity: ColorIntensity,
    faction: String?
): ColorScheme {
    val baseScheme = when (themeType) {
        ThemeType.HOGWARTS -> getHogwartsFactionScheme(faction, darkTheme)
        ThemeType.MIDDLE_EARTH -> getMiddleEarthFactionScheme(faction, darkTheme)
        ThemeType.MCU -> getMCUFactionScheme(faction, darkTheme)
        ThemeType.PROFESSIONAL -> if (darkTheme) professionalDarkScheme() else professionalLightScheme()
    }

    return adjustIntensity(baseScheme, intensity)
}

private fun getHogwartsFactionScheme(faction: String?, darkTheme: Boolean): ColorScheme {
    return when (faction?.lowercase()) {
        "gryffindor" -> if (darkTheme) gryffindorDarkScheme() else gryffindorLightScheme()
        "slytherin" -> if (darkTheme) slytherinDarkScheme() else slytherinLightScheme()
        "ravenclaw" -> if (darkTheme) ravenclawDarkScheme() else ravenclawLightScheme()
        "hufflepuff" -> if (darkTheme) hufflepuffDarkScheme() else hufflepuffLightScheme()
        else -> if (darkTheme) gryffindorDarkScheme() else gryffindorLightScheme() // Default
    }
}

private fun getMiddleEarthFactionScheme(faction: String?, darkTheme: Boolean): ColorScheme {
    return when (faction?.lowercase()) {
        "hobbit" -> hobbitColorScheme(darkTheme)
        "elf" -> elfColorScheme(darkTheme)
        "dwarf" -> dwarfColorScheme(darkTheme)
        "wizard" -> wizardColorScheme(darkTheme)
        else -> hobbitColorScheme(darkTheme) // Default
    }
}

private fun getMCUFactionScheme(faction: String?, darkTheme: Boolean): ColorScheme {
    return when (faction?.lowercase()) {
        "avenger" -> avengerColorScheme(darkTheme)
        "guardian" -> guardianColorScheme(darkTheme)
        "defender" -> defenderColorScheme(darkTheme)
        "agent" -> agentColorScheme(darkTheme)
        else -> avengerColorScheme(darkTheme) // Default
    }
}

// Hogwarts Color Schemes
private fun hogwartsLightScheme() = lightColorScheme(
    primary = HogwartsColors.GryffindorRed,
    onPrimary = Color.White,
    primaryContainer = HogwartsColors.ParchmentDark,
    onPrimaryContainer = HogwartsColors.GryffindorRed,

    secondary = HogwartsColors.GryffindorGold,
    onSecondary = Color.Black,
    secondaryContainer = HogwartsColors.HufflepuffYellow,
    onSecondaryContainer = Color.Black,

    tertiary = HogwartsColors.SlytherinGreen,
    onTertiary = Color.White,
    tertiaryContainer = HogwartsColors.RavenclawBlue,
    onTertiaryContainer = Color.White,

    background = HogwartsColors.Parchment,
    onBackground = Color.Black,

    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = HogwartsColors.ParchmentDark,
    onSurfaceVariant = HogwartsColors.WandWood,

    error = HogwartsColors.GryffindorRed,
    onError = Color.White
)

private fun hogwartsDarkScheme() = darkColorScheme(
    primary = HogwartsColors.GryffindorRed,
    onPrimary = Color.White,
    primaryContainer = HogwartsColors.MagicalPurple,
    onPrimaryContainer = HogwartsColors.GryffindorGold,

    secondary = HogwartsColors.GryffindorGold,
    onSecondary = Color.Black,
    secondaryContainer = HogwartsColors.WandWood,
    onSecondaryContainer = HogwartsColors.GryffindorGold,

    tertiary = HogwartsColors.SlytherinGreen,
    onTertiary = Color.White,
    tertiaryContainer = HogwartsColors.RavenclawBlue,
    onTertiaryContainer = HogwartsColors.RavenclawBronze,

    background = Color(0xFF0D0D0D),
    onBackground = HogwartsColors.Parchment,

    surface = HogwartsColors.MagicalPurple,
    onSurface = HogwartsColors.Parchment,
    surfaceVariant = Color(0xFF2A1A2E),
    onSurfaceVariant = HogwartsColors.SlytherinSilver,

    error = HogwartsColors.GryffindorRed,
    onError = Color.White
)

// Middle Earth Color Schemes
private fun middleEarthLightScheme() = lightColorScheme(
    primary = MiddleEarthColors.ShireGreen,
    onPrimary = Color.White,
    primaryContainer = MiddleEarthColors.ParchmentBeige,
    onPrimaryContainer = MiddleEarthColors.EarthyBrown,

    secondary = MiddleEarthColors.DwarvenGold,
    onSecondary = Color.Black,
    secondaryContainer = MiddleEarthColors.MithrilSilver,
    onSecondaryContainer = MiddleEarthColors.EarthyBrown,

    tertiary = MiddleEarthColors.ElvenBlue,
    onTertiary = Color.White,
    tertiaryContainer = MiddleEarthColors.ForestGreen,
    onTertiaryContainer = Color.White,

    background = MiddleEarthColors.ParchmentBeige,
    onBackground = MiddleEarthColors.EarthyBrown,

    surface = MiddleEarthColors.MoonlightWhite,
    onSurface = MiddleEarthColors.EarthyBrown,
    surfaceVariant = MiddleEarthColors.ParchmentBeige,
    onSurfaceVariant = MiddleEarthColors.StoneGrey,

    error = MiddleEarthColors.MordorRed,
    onError = Color.White
)

private fun middleEarthDarkScheme() = darkColorScheme(
    primary = MiddleEarthColors.ShireGreen,
    onPrimary = Color.White,
    primaryContainer = MiddleEarthColors.ShadowBlack,
    onPrimaryContainer = MiddleEarthColors.ForestGreen,

    secondary = MiddleEarthColors.DwarvenGold,
    onSecondary = Color.Black,
    secondaryContainer = MiddleEarthColors.EarthyBrown,
    onSecondaryContainer = MiddleEarthColors.DwarvenGold,

    tertiary = MiddleEarthColors.ElvenBlue,
    onTertiary = Color.White,
    tertiaryContainer = MiddleEarthColors.ForestGreen,
    onTertiaryContainer = MiddleEarthColors.MithrilSilver,

    background = MiddleEarthColors.ShadowBlack,
    onBackground = MiddleEarthColors.MoonlightWhite,

    surface = Color(0xFF1C1C1C),
    onSurface = MiddleEarthColors.ParchmentBeige,
    surfaceVariant = MiddleEarthColors.EarthyBrown,
    onSurfaceVariant = MiddleEarthColors.MithrilSilver,

    error = MiddleEarthColors.MordorRed,
    onError = Color.White
)

// MCU Color Schemes
private fun mcuLightScheme() = lightColorScheme(
    primary = MCUColors.ArcReactorBlue,
    onPrimary = Color.White,
    primaryContainer = MCUColors.MetallicSilver,
    onPrimaryContainer = MCUColors.StarkTech,

    secondary = MCUColors.IronManRed,
    onSecondary = Color.White,
    secondaryContainer = MCUColors.ThorGold,
    onSecondaryContainer = Color.Black,

    tertiary = MCUColors.VibraniumPurple,
    onTertiary = Color.White,
    tertiaryContainer = MCUColors.HulkGreen,
    onTertiaryContainer = Color.White,

    background = Color(0xFFF5F5F5),
    onBackground = Color.Black,

    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = MCUColors.MetallicSilver,
    onSurfaceVariant = MCUColors.StarkTech,

    error = MCUColors.IronManRed,
    onError = Color.White
)

private fun mcuDarkScheme() = darkColorScheme(
    primary = MCUColors.ArcReactorBlue,
    onPrimary = Color.White,
    primaryContainer = MCUColors.StarkTech,
    onPrimaryContainer = MCUColors.NeonCyan,

    secondary = MCUColors.IronManRed,
    onSecondary = Color.White,
    secondaryContainer = MCUColors.InfinityOrange,
    onSecondaryContainer = Color.Black,

    tertiary = MCUColors.VibraniumPurple,
    onTertiary = Color.White,
    tertiaryContainer = MCUColors.HulkGreen,
    onTertiaryContainer = Color.Black,

    background = MCUColors.SpaceBlack,
    onBackground = Color.White,

    surface = MCUColors.StarkTech,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2A2A3E),
    onSurfaceVariant = MCUColors.MetallicSilver,

    error = MCUColors.IronManRed,
    onError = Color.White
)

// Professional Color Schemes
private fun professionalLightScheme() = lightColorScheme(
    primary = ProfessionalColors.PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = ProfessionalColors.LightGrey,
    onPrimaryContainer = ProfessionalColors.DarkGrey,

    secondary = ProfessionalColors.SecondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = ProfessionalColors.LightGrey,
    onSecondaryContainer = ProfessionalColors.SecondaryTeal,

    tertiary = ProfessionalColors.AccentOrange,
    onTertiary = Color.White,
    tertiaryContainer = ProfessionalColors.WarningAmber,
    onTertiaryContainer = Color.Black,

    background = ProfessionalColors.BackgroundWhite,
    onBackground = Color.Black,

    surface = ProfessionalColors.SurfaceWhite,
    onSurface = Color.Black,
    surfaceVariant = ProfessionalColors.LightGrey,
    onSurfaceVariant = ProfessionalColors.NeutralGrey,

    error = ProfessionalColors.ErrorRed,
    onError = Color.White
)

private fun professionalDarkScheme() = darkColorScheme(
    primary = ProfessionalColors.PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = ProfessionalColors.DarkGrey,
    onPrimaryContainer = ProfessionalColors.PrimaryBlue,

    secondary = ProfessionalColors.SecondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = ProfessionalColors.NeutralGrey,
    onSecondaryContainer = ProfessionalColors.SecondaryTeal,

    tertiary = ProfessionalColors.AccentOrange,
    onTertiary = Color.Black,
    tertiaryContainer = ProfessionalColors.WarningAmber,
    onTertiaryContainer = Color.Black,

    background = ProfessionalColors.BackgroundDark,
    onBackground = Color.White,

    surface = ProfessionalColors.SurfaceDark,
    onSurface = Color.White,
    surfaceVariant = ProfessionalColors.DarkGrey,
    onSurfaceVariant = ProfessionalColors.LightGrey,

    error = ProfessionalColors.ErrorRed,
    onError = Color.White
)

// Intensity adjustment
private fun adjustIntensity(scheme: ColorScheme, intensity: ColorIntensity): ColorScheme {
    return when (intensity) {
        ColorIntensity.PASTEL -> scheme.copy(
            primary = scheme.primary.copy(alpha = 0.7f),
            secondary = scheme.secondary.copy(alpha = 0.7f),
            tertiary = scheme.tertiary.copy(alpha = 0.7f)
        )
        ColorIntensity.NORMAL -> scheme
        ColorIntensity.VIBRANT -> scheme.copy(
            primary = saturate(scheme.primary, 1.2f),
            secondary = saturate(scheme.secondary, 1.2f),
            tertiary = saturate(scheme.tertiary, 1.2f)
        )
    }
}

private fun saturate(color: Color, factor: Float): Color {
    return color // Simplified; in production, you'd adjust HSL saturation
}
