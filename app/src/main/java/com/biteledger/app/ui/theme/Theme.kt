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

// Monochrome dark: charcoal canvas, white primary.
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFFFFF), onPrimary = Color(0xFF121212),
    primaryContainer = Color(0xFF2C2C2C), onPrimaryContainer = Color(0xFFF5F5F5),
    secondary = Color(0xFFC6C6C6), onSecondary = Color(0xFF121212),
    secondaryContainer = Color(0xFF3A3A3A), onSecondaryContainer = Color(0xFFF5F5F5),
    tertiary = Color(0xFFB0B0B0), onTertiary = Color(0xFF121212),
    tertiaryContainer = Color(0xFF303030), onTertiaryContainer = Color(0xFFF5F5F5),
    background = DarkCanvas, onBackground = DarkInk, surface = DarkPaper,
    onSurface = DarkInk, surfaceTint = Color.Transparent,
    surfaceVariant = DarkSoftFill, onSurfaceVariant = DarkMutedInk,
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF181818),
    surfaceContainer = Color(0xFF212121),
    surfaceContainerHigh = Color(0xFF2C2C2C),
    surfaceContainerHighest = Color(0xFF363636),
    outline = DarkOutline, outlineVariant = Color(0xFF3A3A3A),
    error = DestructiveDark
)

// Monochrome light: soft grey canvas, near-black primary.
private val LightColors = lightColorScheme(
    primary = Color(0xFF121212), onPrimary = Color.White,
    primaryContainer = Color(0xFFD9D9D9), onPrimaryContainer = Color(0xFF121212),
    secondary = Color(0xFF5F5F5F), onSecondary = Color.White,
    secondaryContainer = Color(0xFFC9C9C9), onSecondaryContainer = Color(0xFF121212),
    tertiary = Color(0xFF6E6E6E), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0E0E0), onTertiaryContainer = Color(0xFF121212),
    background = CanvasColor, onBackground = Ink, surface = Paper,
    onSurface = Ink, surfaceTint = Color.Transparent,
    surfaceVariant = SoftFill, onSurfaceVariant = MutedInk,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEEEEE),
    surfaceContainer = Color(0xFFE6E6E6),
    surfaceContainerHigh = Color(0xFFD9D9D9),
    surfaceContainerHighest = Color(0xFFCFCFCF),
    outline = LightOutline, outlineVariant = Color(0xFFC9C9C9),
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

/** Stock Material 3 type scale (full sizes, line heights, tracking). */
val M3Type = Typography()

@Composable
fun BiteTheme(
    dark: Boolean,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    // The monochrome palette is fixed. Wallpaper-based dynamic color is opt-in only.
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
