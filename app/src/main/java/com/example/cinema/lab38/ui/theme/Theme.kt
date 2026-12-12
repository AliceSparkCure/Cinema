package com.example.cinema.lab38.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Purple,
    onPrimary = OnPrimary,
    primaryContainer = LightTeal,
    onPrimaryContainer = OnSurface,
    secondary = PurpleBlue,
    onSecondary = OnPrimary,
    secondaryContainer = LightTeal,
    onSecondaryContainer = OnSurface,
    tertiary = TealMuted,
    onTertiary = OnPrimary,
    tertiaryContainer = GreenLight,
    onTertiaryContainer = OnSurface,
    background = BgLight,
    onBackground = OnSurface,
    surface = SurfaceLight,
    onSurface = OnSurface,
    surfaceVariant = GrayLight,
    onSurfaceVariant = OnSurface,
    outline = GrayLight,
)

@Composable
fun CinemaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = CinemaTypography,
        content = content
    )
}