package com.biteledger.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Monochrome palette (matches the Person details design).
val CanvasColor = Color(0xFFF5F5F5)
val Paper = Color(0xFFF5F5F5)
val SoftFill = Color(0xFFD9D9D9)
val LightOutline = Color(0xFF8A8A8A)
val Hairline = Color.Transparent
val Ink = Color(0xFF121212)
val MutedInk = Color(0xFF5F5F5F)
val Positive = Color(0xFF121212)
val Destructive = Color(0xFFBA1A1A)
val MutedCoral = Color(0xFF6B5F56)

// Dark mode.
val DarkCanvas = Color(0xFF0E0E0E)
val DarkPaper = Color(0xFF0E0E0E)
val DarkSoftFill = Color(0xFF2C2C2C)
val DarkOutline = Color(0xFF757575)
val DarkInk = Color(0xFFF5F5F5)
val DarkMutedInk = Color(0xFF9E9E9E)
val PositiveDark = Color(0xFFF5F5F5)
val DestructiveDark = Color(0xFFFFB4AB)

/** Semantic colors for the Home screen. */
@Immutable
data class BiteSemanticColors(
    val heroContainer: Color,
    val heroOnContainer: Color,
    val owedAccent: Color,
    val chipSelectedContainer: Color,
    val chipSelectedContent: Color,
    val buttonTonalContainer: Color,
    val buttonTonalContent: Color,
    val avatarContainer: Color,
    val avatarText: Color,
    val navBarContainer: Color,
    val navIndicator: Color
)

val LightSemanticColors = BiteSemanticColors(
    heroContainer = Color(0xFFD9D9D9),
    heroOnContainer = Color(0xFF121212),
    owedAccent = Color(0xFF121212),
    chipSelectedContainer = Color(0xFFD9D9D9),
    chipSelectedContent = Color(0xFF121212),
    buttonTonalContainer = Color(0xFFD9D9D9),
    buttonTonalContent = Color(0xFF121212),
    avatarContainer = Color(0xFFD9D9D9),
    avatarText = Color(0xFF121212),
    navBarContainer = Color(0xFFE6E6E6),
    navIndicator = Color(0xFFC9C9C9)
)

val DarkSemanticColors = BiteSemanticColors(
    heroContainer = Color(0xFF2C2C2C),
    heroOnContainer = Color(0xFFF5F5F5),
    owedAccent = Color(0xFFFFFFFF),
    chipSelectedContainer = Color(0xFF3A3A3A),
    chipSelectedContent = Color(0xFFF5F5F5),
    buttonTonalContainer = Color(0xFF2C2C2C),
    buttonTonalContent = Color(0xFFF5F5F5),
    avatarContainer = Color(0xFF2C2C2C),
    avatarText = Color(0xFFF5F5F5),
    navBarContainer = Color(0xFF181818),
    navIndicator = Color(0xFF3A3A3A)
)
