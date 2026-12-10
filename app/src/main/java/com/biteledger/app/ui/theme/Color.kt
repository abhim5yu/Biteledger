package com.biteledger.app.ui.theme

import androidx.compose.ui.graphics.Color

// ---- Light: canvas white, cards tinted, chips deeper tint ----
val CanvasColor = Color(0xFFFFFFFF)     // canvas (surface-container-lowest)
val Paper = Color(0xFFF2F2F2)           // bento cards (surface-container)
val SoftFill = Color(0xFFE4E4E4)        // chips, avatars, nested tiles (surface-container-high)
val LightOutline = Color(0xFFD0D0D0)    // 1px dividers only
val Hairline = Color.Transparent
val Ink = Color(0xFF171717)
val MutedInk = Color(0xFF5C5C5C)        // ~6:1 on Paper
val Positive = Color(0xFF1F7A4D)        // ~4.7:1 on Paper
val Destructive = Color(0xFFB3261E)     // ~5.9:1 on Paper
val MutedCoral = Color(0xFF5C5C5C)

// ---- Dark: tonal charcoal, not pure black ----
val DarkCanvas = Color(0xFF101010)
val DarkPaper = Color(0xFF1C1C1C)
val DarkSoftFill = Color(0xFF2A2A2A)
val DarkOutline = Color(0xFF3A3A3A)
val DarkInk = Color(0xFFF5F5F5)
val DarkMutedInk = Color(0xFFA3A3A3)
val PositiveDark = Color(0xFF7FD9A8)
val DestructiveDark = Color(0xFFFFB4AB)
