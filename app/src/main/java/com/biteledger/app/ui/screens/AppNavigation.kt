package com.biteledger.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.biteledger.app.ui.components.FloatingBottomNav

@Composable
fun AppBottomNavigation(
    modifier: Modifier = Modifier,
    selected: String,
    onHome: () -> Unit,
    onPeople: () -> Unit,
    onSettings: () -> Unit
) {
    FloatingBottomNav(
        selected = selected,
        onHome = onHome,
        onPeople = onPeople,
        onSettings = onSettings,
        modifier = modifier
    )
}
