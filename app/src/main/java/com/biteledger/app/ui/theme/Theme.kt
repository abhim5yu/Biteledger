package com.biteledger.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Lime = Color(0xFFB9CCB5)
val Obsidian = DarkCanvas
val Muted = MutedInk

val LocalDark = staticCompositionLocalOf { false }

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9CCB5),
    onPrimary = Color(0xFF243528),
    secondary = Color(0xFFC9D0C2),
    onSecondary = Color(0xFF30382F),
    secondaryContainer = Color(0xFF384638),
    onSecondaryContainer = Color(0xFFDCE8D8),
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkPaper,
    onSurface = DarkInk,
    surfaceTint = Color.Transparent,
    surfaceVariant = DarkSoftFill,
    onSurfaceVariant = DarkMutedInk,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = DestructiveDark
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF38664B),
    onPrimary = Color.White,
    secondary = Color(0xFF526B58),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8DC),
    onSecondaryContainer = Color(0xFF203A29),
    background = CanvasColor,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceTint = Color.Transparent,
    surfaceVariant = SoftFill,
    onSurfaceVariant = MutedInk,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = Destructive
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
