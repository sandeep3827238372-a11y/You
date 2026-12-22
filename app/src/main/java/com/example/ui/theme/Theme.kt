package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme =
    lightColorScheme(
        primary = EmeraldPrimary,
        onPrimary = EmeraldOnPrimary,
        primaryContainer = EmeraldPrimaryContainer,
        onPrimaryContainer = EmeraldOnPrimaryContainer,
        secondary = SlateSecondary,
        onSecondary = SlateOnSecondary,
        secondaryContainer = SlateSecondaryContainer,
        onSecondaryContainer = SlateOnSecondaryContainer,
        tertiary = AmberTertiary,
        onTertiary = AmberOnTertiary,
        tertiaryContainer = AmberTertiaryContainer,
        onTertiaryContainer = AmberOnTertiaryContainer,
        background = PaperBackground,
        onBackground = InkOnBackground,
        surface = PaperSurface,
        onSurface = InkOnBackground,
        surfaceVariant = PaperSurfaceVariant,
        onSurfaceVariant = InkMuted,
        outline = OutlineStrong,
        outlineVariant = OutlineSubtle,
        error = ErrorLight,
        errorContainer = ErrorContainerLight,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = DarkEmeraldPrimary,
        onPrimary = DarkEmeraldOnPrimary,
        primaryContainer = DarkEmeraldContainer,
        onPrimaryContainer = DarkEmeraldOnContainer,
        secondary = DarkEmeraldPrimary,
        onSecondary = DarkEmeraldOnPrimary,
        secondaryContainer = DarkSurfaceVariant,
        onSecondaryContainer = DarkOnBackground,
        tertiary = DarkAmberTertiary,
        onTertiary = DarkEmeraldOnPrimary,
        tertiaryContainer = DarkAmberContainer,
        onTertiaryContainer = DarkAmberOnContainer,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnBackground,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkMuted,
        outline = DarkMuted,
        outlineVariant = DarkOutline,
        error = ErrorDark,
        errorContainer = ErrorContainerDark,
    )

val AppShapes =
    Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(22.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

@Composable
fun NeetEssayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
