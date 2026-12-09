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
val Muted = Color(0xFF8E929B)

val LocalDark = staticCompositionLocalOf { true }

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color(0xFF111111),
    secondaryContainer = Color(0xFF242424),
    onSecondaryContainer = Color.White,
    background = Color(0xFF101010),
    onBackground = Color.White,
    surface = Color(0xFF171717),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFFAAAAAA),
    outline = Color(0xFF353535),
    outlineVariant = Color(0xFF353535),
    error = Color(0xFFFF7A7A)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF171717),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFF2F2F2),
    onSecondaryContainer = Color(0xFF171717),
    background = Color.White,
    onBackground = Color(0xFF171717),
    surface = Color.White,
    onSurface = Color(0xFF171717),
    surfaceVariant = Color(0xFFF3F3F3),
    onSurfaceVariant = Color(0xFF737373),
    outline = Color(0xFFE3E3E3),
    outlineVariant = Color(0xFFE3E3E3),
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
