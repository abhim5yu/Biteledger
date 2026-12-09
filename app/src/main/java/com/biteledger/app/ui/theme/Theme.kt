package com.biteledger.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Lime = Color(0xFFB8EF45)

private val DarkColors = darkColorScheme(
    primary = Lime,
    onPrimary = Color(0xFF101010),
    background = Color(0xFF101010),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1B1B1B),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF262626),
    onSurfaceVariant = Color(0xFFA7A7A7),
    outline = Color(0xFF303030),
    error = Color(0xFFEE7777)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF8BC220),
    onPrimary = Color(0xFF111111),
    background = Color(0xFFF7F6F1),
    onBackground = Color(0xFF1B1C18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1C18),
    surfaceVariant = Color(0xFFEFEEE7),
    onSurfaceVariant = Color(0xFF5F6055),
    outline = Color(0xFFDAD9D0),
    error = Color(0xFFB3261E)
)

@Composable
fun BiteTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
