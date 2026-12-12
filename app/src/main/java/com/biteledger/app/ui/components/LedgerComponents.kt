package com.biteledger.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.ui.initials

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
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        content = body
    )
}

@Composable
fun CleanFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 40.dp),
        shape = androidx.compose.material3.ShapeDefaults.Small,
        color = if (selected) scheme.secondaryContainer else scheme.surface,
        border = if (selected) null else BorderStroke(1.dp, scheme.outline),
        tonalElevation = 0.dp
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = scheme.onSecondaryContainer
                )
            }
            Text(
                label,
                color = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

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
    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = scheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = active == "Home",
            onClick = onHome,
            icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = scheme.secondaryContainer,
                selectedIconColor = scheme.onSecondaryContainer,
                unselectedIconColor = scheme.onSurfaceVariant,
                selectedTextColor = scheme.onSurface,
                unselectedTextColor = scheme.onSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = active == "People",
            onClick = onPeople,
            icon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            label = { Text("People") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = scheme.secondaryContainer,
                selectedIconColor = scheme.onSecondaryContainer,
                unselectedIconColor = scheme.onSurfaceVariant,
                selectedTextColor = scheme.onSurface,
                unselectedTextColor = scheme.onSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = active == "Settings",
            onClick = onSettings,
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
            label = { Text("Settings") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = scheme.secondaryContainer,
                selectedIconColor = scheme.onSecondaryContainer,
                unselectedIconColor = scheme.onSurfaceVariant,
                selectedTextColor = scheme.onSurface,
                unselectedTextColor = scheme.onSurfaceVariant
            )
        )
    }
}

@Composable
fun InitialsAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier.size(size).clip(CircleShape).background(scheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials(name).uppercase(),
            color = scheme.onSecondaryContainer,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
