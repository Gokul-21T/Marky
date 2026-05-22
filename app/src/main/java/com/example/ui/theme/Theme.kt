package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GoldAmber,
    secondary = LightGold,
    tertiary = AccentBlue,
    background = BgSlate,
    surface = SurfaceSlate,
    surfaceVariant = BorderSlate,
    onPrimary = BgSlate,
    onSecondary = BgSlate,
    onBackground = CreamWhite,
    onSurface = CreamWhite,
    onSurfaceVariant = LightSlate,
    error = AlertRed
)

private val LightColorScheme = lightColorScheme(
    primary = DarkGold,
    secondary = GoldAmber,
    tertiary = AccentBlue,
    background = CreamWhite,
    surface = LightSlate,
    surfaceVariant = MediumSlate,
    onPrimary = CreamWhite,
    onSecondary = CreamWhite,
    onBackground = BgSlate,
    onSurface = BgSlate,
    onSurfaceVariant = SurfaceSlate,
    error = AlertRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force exquisite dark theme as the default map vibe
    dynamicColor: Boolean = false, // Curate brand identity rather than generic dynamic overrides
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
