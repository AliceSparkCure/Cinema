package com.example.cinema.lab44.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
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
    error = Purple,
)

private val DarkColors = darkColorScheme(
    primary = PurpleDark,
    onPrimary = OnPrimaryDk,
    primaryContainer = Purple,
    onPrimaryContainer = OnSurfaceDk,
    secondary = PurpleBlueDark,
    onSecondary = OnPrimaryDk,
    secondaryContainer = Purple,
    onSecondaryContainer = OnSurfaceDk,
    tertiary = TealDark,
    onTertiary = OnPrimaryDk,
    tertiaryContainer = GreenDark,
    onTertiaryContainer = OnPrimaryDk,
    background = BgDark,
    onBackground = OnSurfaceDk,
    surface = SurfaceDark,
    onSurface = OnSurfaceDk,
    surfaceVariant = Color2Gray(),
    onSurfaceVariant = OnSurfaceDk,
    outline = Color2Gray(),
    error = PurpleDark,
)

private fun Color2Gray() = Color_Light()
private fun Color_Light() = androidx.compose.ui.graphics.Color(0xFF6E5A6E)

@Composable
fun CinemaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CinemaTypography,
        content = content
    )
}