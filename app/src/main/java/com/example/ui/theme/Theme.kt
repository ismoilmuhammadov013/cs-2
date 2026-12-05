package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TacticalDarkColorScheme = darkColorScheme(
    primary = AttackerAmber,
    onPrimary = TacticalBgDark,
    primaryContainer = TacticalSurfaceVariant,
    onPrimaryContainer = TacticalTextPrimary,
    secondary = DefenderCyan,
    onSecondary = TacticalBgDark,
    secondaryContainer = TacticalSurfaceVariant,
    onSecondaryContainer = TacticalTextPrimary,
    tertiary = TacticalEmerald,
    onTertiary = TacticalBgDark,
    background = TacticalBgDark,
    onBackground = TacticalTextPrimary,
    surface = TacticalSurface,
    onSurface = TacticalTextPrimary,
    surfaceVariant = TacticalSurfaceVariant,
    onSurfaceVariant = TacticalTextSecondary,
    error = TacticalCrimson,
    onError = TacticalTextPrimary,
    outline = TacticalBorder
)

@Composable
fun QalqonStrikeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
