package com.example.aismarttracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable

private val LightColorPalette = lightColors(
    primary = PrimaryBlue,
    primaryVariant = PrimaryDarkBlue,
    secondary = SecondaryGreen,
    secondaryVariant = SecondaryDarkGreen,
    background = BackgroundLight,
    surface = SurfaceWhite,
    onPrimary = SurfaceWhite,
    onSecondary = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val DarkColorPalette = darkColors(
    primary = PrimaryLightBlue,
    primaryVariant = PrimaryBlue,
    secondary = SecondaryLightGreen,
    secondaryVariant = SecondaryGreen,
    background = TextPrimary,
    surface = TextPrimary.copy(alpha = 0.8f),
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = SurfaceWhite,
    onSurface = SurfaceWhite
)

@Composable
fun AISmartHabitTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        DarkColorPalette
    } else {
        LightColorPalette
    }

    MaterialTheme(
        colors = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}