package com.Xehnopo2.Ponzuw.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TempleColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Obsidian,
    primaryContainer = SurfaceWarm,
    onPrimaryContainer = GoldLight,
    secondary = Lapis,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceRaised,
    onSecondaryContainer = LapisGlow,
    tertiary = Sand,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = TextPrimary,
    surface = SurfaceDeep,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    outlineVariant = SurfaceInert,
    error = Carnelian,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TempleColorScheme,
        typography = AppTypography,
        content = content
    )
}
