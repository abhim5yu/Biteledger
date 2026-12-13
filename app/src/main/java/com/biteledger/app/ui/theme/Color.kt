package com.biteledger.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Material 3 sage palette. Values follow the Home screen design spec.
val CanvasColor = Color(0xFFF8FAF6)
val Paper = Color(0xFFF8FAF6)
val SoftFill = Color(0xFFE0E4DD)
val LightOutline = Color(0xFF727971)
val Hairline = Color.Transparent
val Ink = Color(0xFF191C19)
val MutedInk = Color(0xFF424942)
val Positive = Color(0xFF146C2E)
val Destructive = Color(0xFFBA1A1A)
val MutedCoral = Color(0xFF6B5F56)

// Dark mode.
val DarkCanvas = Color(0xFF111411)
val DarkPaper = Color(0xFF111411)
val DarkSoftFill = Color(0xFF2C312D)
val DarkOutline = Color(0xFF8C938B)
val DarkInk = Color(0xFFE1E3DF)
val DarkMutedInk = Color(0xFFC2C8C0)
val PositiveDark = Color(0xFF81C995)
val DestructiveDark = Color(0xFFFFB4AB)

/** Semantic colors for the Home screen, taken 1:1 from the design spec. */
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
    heroContainer = Color(0xFFDCE7DC),
    heroOnContainer = Color(0xFF101F14),
    owedAccent = Color(0xFF146C2E),
    chipSelectedContainer = Color(0xFFD3E8D4),
    chipSelectedContent = Color(0xFF101F14),
    buttonTonalContainer = Color(0xFFE0E5DD),
    buttonTonalContent = Color(0xFF191C19),
    avatarContainer = Color(0xFFE0E4DD),
    avatarText = Color(0xFF191C19),
    navBarContainer = Color(0xFFEFF2EC),
    navIndicator = Color(0xFFD3E8D4)
)

val DarkSemanticColors = BiteSemanticColors(
    heroContainer = Color(0xFF232B24),
    heroOnContainer = Color(0xFFE1E3DF),
    owedAccent = Color(0xFF81C995),
    chipSelectedContainer = Color(0xFF2B3D2F),
    chipSelectedContent = Color(0xFFD3E8D4),
    buttonTonalContainer = Color(0xFF2C312D),
    buttonTonalContent = Color(0xFFE1E3DF),
    avatarContainer = Color(0xFF2C312D),
    avatarText = Color(0xFFE1E3DF),
    navBarContainer = Color(0xFF1D201D),
    navIndicator = Color(0xFF2B3D2F)
)
