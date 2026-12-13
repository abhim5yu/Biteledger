package com.biteledger.app.ui.theme

import androidx.compose.runtime.Composable

/** Home-screen semantic colors for the current light/dark theme. */
@Composable
fun biteColors(): BiteSemanticColors =
    if (LocalDark.current) DarkSemanticColors else LightSemanticColors
