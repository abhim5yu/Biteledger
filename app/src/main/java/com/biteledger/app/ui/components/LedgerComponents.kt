package com.biteledger.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import com.biteledger.app.ui.theme.Hairline
import com.biteledger.app.ui.theme.Ink
import com.biteledger.app.ui.theme.MutedInk
import com.biteledger.app.ui.theme.Paper
import com.biteledger.app.ui.theme.SoftFill

@Composable
fun CleanLedgerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val body: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(padding), content = content)
    }
    if (onClick == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = Paper,
            contentColor = Ink,
            border = BorderStroke(1.dp, Hairline),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            content = body
        )
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = Paper,
            contentColor = Ink,
            border = BorderStroke(1.dp, Hairline),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            content = body
        )
    }
}

@Composable
fun CleanFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CircleShape
    Box(
        modifier.heightIn(min = 48.dp).clip(shape)
            .background(if (selected) SoftFill else Paper)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) Ink else Hairline,
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 19.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = Ink,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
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
    Surface(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = 16.dp)
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(28.dp),
        color = Paper,
        contentColor = Ink,
        border = BorderStroke(1.dp, Hairline),
        tonalElevation = 0.dp,
        shadowElevation = 6.dp
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingNavItem("⌂", "Home", active == "Home", onHome)
            FloatingNavItem("♧", "People", active == "People", onPeople)
            FloatingNavItem("⚙", "Settings", active == "Settings", onSettings)
        }
    }
}

@Composable
private fun FloatingNavItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(16.dp))
            .background(if (selected) SoftFill else Paper)
            .clickable(onClick = onClick)
            .padding(horizontal = 25.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 22.sp, color = if (selected) Ink else MutedInk)
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Ink else MutedInk
        )
    }
}

@Composable
fun InitialsAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    Box(
        modifier.size(size).clip(CircleShape).background(SoftFill)
            .border(1.dp, Hairline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials(name).uppercase(),
            color = Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
