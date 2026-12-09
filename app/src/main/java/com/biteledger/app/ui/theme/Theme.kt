package com.biteledger.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Lime = Color(0xFFC6F432)
val Obsidian = Color(0xFF0B0C0E)
val Muted = Color(0xFF8E929B)

/** True when the app is currently drawn with the dark scheme. */
val LocalDark = staticCompositionLocalOf { true }

private val DarkColors = darkColorScheme(
    primary = Lime,
    onPrimary = Obsidian,
    secondaryContainer = Color(0xFF181A1E),
    onSecondaryContainer = Color.White,
    background = Obsidian,
    onBackground = Color.White,
    surface = Color(0xFF141619),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF181A1E),
    onSurfaceVariant = Muted,
    outline = Color(0x14FFFFFF),
    outlineVariant = Color(0x14FFFFFF),
    error = Color(0xFFFF7A7A)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF8BC220),
    onPrimary = Color(0xFF111111),
    secondaryContainer = Color(0xFFEFEEE7),
    onSecondaryContainer = Color(0xFF1B1C18),
    background = Color(0xFFF7F6F1),
    onBackground = Color(0xFF1B1C18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1C18),
    surfaceVariant = Color(0xFFEFEEE7),
    onSurfaceVariant = Color(0xFF5F6055),
    outline = Color(0xFFDAD9D0),
    outlineVariant = Color(0xFFDAD9D0),
    error = Color(0xFFB3261E)
)

@Composable
fun BiteTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            content = content
        )
    }
}
