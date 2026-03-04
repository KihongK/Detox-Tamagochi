package com.detox.tamagotchi.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Health-based palette
val HealthyGreen = Color(0xFF4CAF50)
val WarningYellow = Color(0xFFFFC107)
val CriticalRed = Color(0xFFF44336)

// Primary palette
val Green80 = Color(0xFFA5D6A7)
val Green40 = Color(0xFF2E7D32)
val GreenGrey80 = Color(0xFFB2DFDB)
val GreenGrey40 = Color(0xFF00695C)

// Secondary palette
val Teal80 = Color(0xFF80CBC4)
val Teal40 = Color(0xFF00796B)

// Tertiary palette
val LightGreen80 = Color(0xFFDCEDC8)
val LightGreen40 = Color(0xFF558B2F)

// Surface colors
val SurfaceLight = Color(0xFFFAFDF7)
val SurfaceDark = Color(0xFF1A1C1A)

val LightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Green80,
    onPrimaryContainer = Color(0xFF002204),
    secondary = Teal40,
    onSecondary = Color.White,
    secondaryContainer = Teal80,
    onSecondaryContainer = Color(0xFF002019),
    tertiary = LightGreen40,
    onTertiary = Color.White,
    tertiaryContainer = LightGreen80,
    onTertiaryContainer = Color(0xFF0D2600),
    surface = SurfaceLight,
    onSurface = Color(0xFF1A1C1A),
    surfaceVariant = Color(0xFFDDE5D8),
    onSurfaceVariant = Color(0xFF414941),
    background = SurfaceLight,
    onBackground = Color(0xFF1A1C1A),
)

val DarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Color(0xFF003909),
    primaryContainer = Green40,
    onPrimaryContainer = Green80,
    secondary = Teal80,
    onSecondary = Color(0xFF00382D),
    secondaryContainer = Teal40,
    onSecondaryContainer = Teal80,
    tertiary = LightGreen80,
    onTertiary = Color(0xFF1A3A00),
    tertiaryContainer = LightGreen40,
    onTertiaryContainer = LightGreen80,
    surface = SurfaceDark,
    onSurface = Color(0xFFE1E3DE),
    surfaceVariant = Color(0xFF414941),
    onSurfaceVariant = Color(0xFFC1C9BF),
    background = SurfaceDark,
    onBackground = Color(0xFFE1E3DE),
)
