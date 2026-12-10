package com.biteledger.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Lime = Color.White
val Obsidian = Color(0xFF0B0C0E)
val Muted = MutedInk

val LocalDark = staticCompositionLocalOf { false }

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Ink,
    secondaryContainer = Color(0xFF242424),
    onSecondaryContainer = Color.White,
    background = Color(0xFF101010),
    onBackground = Color.White,
    surface = Color(0xFF202020),
    onSurface = Color.White,
    surfaceTint = Color.Transparent,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFAAAAAA),
    outline = Color(0xFF3A3A3A),
    outlineVariant = Color(0xFF3A3A3A),
    error = Color(0xFFFF7A7A)
)

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    secondary = SoftFill,
    onSecondary = Ink,
    secondaryContainer = SoftFill,
    onSecondaryContainer = Ink,
    background = CanvasColor,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceTint = Color.Transparent,
    surfaceVariant = SoftFill,
    onSurfaceVariant = MutedInk,
    outline = Hairline,
    outlineVariant = Hairline,
    error = Destructive
)

@Composable
fun BiteTheme(
    dark: Boolean,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Dynamic wallpaper palettes are intentionally not applied. BiteLedger uses a fixed editorial palette.
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            content = content
        )
    }
}
