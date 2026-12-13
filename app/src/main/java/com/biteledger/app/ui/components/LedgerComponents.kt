package com.biteledger.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.ui.initials
import com.biteledger.app.ui.theme.biteColors

@Composable
fun CleanLedgerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val body: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(padding), content = content)
    }
    Surface(
        onClick = onClick ?: {},
        modifier = modifier.fillMaxWidth(),
        enabled = onClick != null,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        content = body
    )
}

/**
 * Material 3 bottom NavigationBar: 80dp, flat system-anchored edge (no rounded corners),
 * 64x32 stadium active indicator.
 */
@Composable
fun FloatingBottomNav(
    selected: String,
    onHome: () -> Unit,
    onPeople: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = if (selected == "History") "Home" else selected
    val scheme = MaterialTheme.colorScheme
    val semantic = biteColors()
    val itemColors = NavigationBarItemDefaults.colors(
        indicatorColor = semantic.navIndicator,
        selectedIconColor = semantic.chipSelectedContent,
        unselectedIconColor = scheme.onSurfaceVariant,
        selectedTextColor = scheme.onSurface,
        unselectedTextColor = scheme.onSurfaceVariant
    )
    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = semantic.navBarContainer,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = active == "Home",
            onClick = onHome,
            icon = { Icon(if (active == "Home") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = null) },
            label = { Text("Home") },
            alwaysShowLabel = true,
            colors = itemColors
        )
        NavigationBarItem(
            selected = active == "People",
            onClick = onPeople,
            icon = { Icon(if (active == "People") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = null) },
            label = { Text("People") },
            alwaysShowLabel = true,
            colors = itemColors
        )
        NavigationBarItem(
            selected = active == "Settings",
            onClick = onSettings,
            icon = { Icon(if (active == "Settings") Icons.Filled.Settings else Icons.Outlined.Settings, contentDescription = null) },
            label = { Text("Settings") },
            alwaysShowLabel = true,
            colors = itemColors
        )
    }
}

/**
 * Circular initials avatar. By default it picks a tonal color per name; pass
 * [containerColor] / [contentColor] to force one fixed pair.
 */
@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val scheme = MaterialTheme.colorScheme
    val tonalColors = listOf(
        scheme.primaryContainer to scheme.onPrimaryContainer,
        scheme.secondaryContainer to scheme.onSecondaryContainer,
        scheme.tertiaryContainer to scheme.onTertiaryContainer
    )
    val colorIndex = Math.floorMod(name.lowercase().hashCode() + name.length * 17, tonalColors.size)
    val (autoContainer, autoContent) = tonalColors[colorIndex]
    Box(
        modifier.size(size).clip(CircleShape).background(containerColor ?: autoContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials(name).uppercase(),
            color = contentColor ?: autoContent,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
