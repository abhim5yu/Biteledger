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

// Fallback palette for devices without Android 12+ wallpaper-based dynamic color.
private val DarkColors = darkColorScheme(
    primary = Color(0xFFB5D8BC), onPrimary = Color(0xFF173522),
    primaryContainer = Color(0xFF294B35), onPrimaryContainer = Color(0xFFD2EBD5),
    secondary = Color(0xFFC1CDBF), onSecondary = Color(0xFF29352B),
    secondaryContainer = Color(0xFF354638), onSecondaryContainer = Color(0xFFDCE8D9),
    tertiary = Color(0xFFE2C6A5), onTertiary = Color(0xFF3E2D18),
    tertiaryContainer = Color(0xFF59452D), onTertiaryContainer = Color(0xFFFBE0BD),
    background = DarkCanvas, onBackground = DarkInk, surface = DarkPaper,
    onSurface = DarkInk, surfaceTint = Color.Transparent,
    surfaceVariant = DarkSoftFill, onSurfaceVariant = DarkMutedInk,
    surfaceContainerLowest = Color(0xFF0C110D),
    surfaceContainerLow = Color(0xFF171E18),
    surfaceContainer = Color(0xFF1C241D),
    surfaceContainerHigh = Color(0xFF252D26),
    surfaceContainerHighest = Color(0xFF303931),
    outline = DarkOutline, outlineVariant = Color(0xFF354036),
    error = DestructiveDark
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF38664A), onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EBDD), onPrimaryContainer = Color(0xFF102F1C),
    secondary = Color(0xFF526B58), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8DC), onSecondaryContainer = Color(0xFF203A29),
    tertiary = Color(0xFF765A39), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E0C7), onTertiaryContainer = Color(0xFF2B1B07),
    background = CanvasColor, onBackground = Ink, surface = Paper,
    onSurface = Ink, surfaceTint = Color.Transparent,
    surfaceVariant = SoftFill, onSurfaceVariant = MutedInk,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4ED),
    surfaceContainer = Color(0xFFEBEFE7),
    surfaceContainerHigh = Color(0xFFE4EAE1),
    surfaceContainerHighest = Color(0xFFDDE5DA),
    outline = LightOutline, outlineVariant = Color(0xFFD6DED3),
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

@Composable
fun BiteTheme(
    dark: Boolean,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    // 60/30/10 color balance: neutral surface roles dominate, tonal containers
    // group related content, and primary/tertiary roles provide restrained accents.
    // Android 12+ derives these roles from the user's wallpaper; older versions
    // retain BiteLedger's sage fallback palette.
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
