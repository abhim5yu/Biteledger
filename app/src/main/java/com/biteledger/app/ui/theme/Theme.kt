package com.biteledger.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Lime = Color.White
val Obsidian = DarkCanvas
val Muted = MutedInk

val LocalDark = staticCompositionLocalOf { false }

private val DarkColors = darkColorScheme(
    primary = DarkInk,
    onPrimary = Color(0xFF111111),
    secondary = DarkSoftFill,
    onSecondary = DarkInk,
    secondaryContainer = DarkSoftFill,
    onSecondaryContainer = DarkInk,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkPaper,
    onSurface = DarkInk,
    surfaceTint = Color.Transparent,
    surfaceVariant = DarkSoftFill,
    onSurfaceVariant = DarkMutedInk,
    outline = Color.Transparent,
    outlineVariant = Color.Transparent,
    error = DarkInk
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
    outline = Color.Transparent,
    outlineVariant = Color.Transparent,
    error = Ink
)

@Composable
fun BiteTheme(
    dark: Boolean,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            content = content
        )
    }
}
