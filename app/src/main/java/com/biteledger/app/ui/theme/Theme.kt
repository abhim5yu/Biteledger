package com.biteledger.app.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Lime = Color(0xFFB9CCB5)
val Obsidian = DarkCanvas
val Muted = MutedInk
val LocalDark = staticCompositionLocalOf { false }

// Dark scheme from the design spec (background #111411, containers #1D201D).
private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C995), onPrimary = Color(0xFF003914),
    primaryContainer = Color(0xFF2B3D2F), onPrimaryContainer = Color(0xFFD3E8D4),
    secondary = Color(0xFFC1CDBF), onSecondary = Color(0xFF29352B),
    secondaryContainer = Color(0xFF2B3D2F), onSecondaryContainer = Color(0xFFD3E8D4),
    tertiary = Color(0xFFE2C6A5), onTertiary = Color(0xFF3E2D18),
    tertiaryContainer = Color(0xFF59452D), onTertiaryContainer = Color(0xFFFBE0BD),
    background = DarkCanvas, onBackground = DarkInk, surface = DarkPaper,
    onSurface = DarkInk, surfaceTint = Color.Transparent,
    surfaceVariant = DarkSoftFill, onSurfaceVariant = DarkMutedInk,
    surfaceContainerLowest = Color(0xFF0C0F0C),
    surfaceContainerLow = Color(0xFF191C19),
    surfaceContainer = Color(0xFF1D201D),
    surfaceContainerHigh = Color(0xFF272B27),
    surfaceContainerHighest = Color(0xFF323632),
    outline = DarkOutline, outlineVariant = Color(0xFF424942),
    error = DestructiveDark
)

// Light scheme from the design spec (background #F8FAF6, containers #EFF2EC).
private val LightColors = lightColorScheme(
    primary = Color(0xFF146C2E), onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E8D4), onPrimaryContainer = Color(0xFF101F14),
    secondary = Color(0xFF526B58), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E8D4), onSecondaryContainer = Color(0xFF101F14),
    tertiary = Color(0xFF765A39), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E0C7), onTertiaryContainer = Color(0xFF2B1B07),
    background = CanvasColor, onBackground = Ink, surface = Paper,
    onSurface = Ink, surfaceTint = Color.Transparent,
    surfaceVariant = SoftFill, onSurfaceVariant = MutedInk,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F6F0),
    surfaceContainer = Color(0xFFEFF2EC),
    surfaceContainerHigh = Color(0xFFE9ECE5),
    surfaceContainerHighest = Color(0xFFE0E4DD),
    outline = LightOutline, outlineVariant = Color(0xFFC2C8C0),
    error = Destructive
)

private val BiteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

private val BiteTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold, letterSpacing = (-1.8).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold, letterSpacing = (-1.4).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp)
)

/** Stock Material 3 type scale (full sizes, line heights, tracking) used by the Home screen. */
val M3Type = Typography()

@Composable
fun BiteTheme(
    dark: Boolean,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    // The spec palette is fixed. Wallpaper-based dynamic color is opt-in only.
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(
            colorScheme = colors,
            typography = BiteTypography,
            shapes = BiteShapes,
            content = content
        )
    }
}
