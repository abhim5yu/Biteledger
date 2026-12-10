package com.biteledger.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.ui.theme.Hairline
import com.biteledger.app.ui.theme.Ink
import com.biteledger.app.ui.theme.MutedInk
import com.biteledger.app.ui.theme.Paper
import com.biteledger.app.ui.theme.SoftFill

@Composable
fun AppBottomNavigation(
    modifier: Modifier = Modifier,
    selected: String,
    onHome: () -> Unit,
    onPeople: () -> Unit,
    onSettings: () -> Unit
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
            NavItem("⌂", "Home", active == "Home", onHome)
            NavItem("♧", "People", active == "People", onPeople)
            NavItem("⚙", "Settings", active == "Settings", onSettings)
        }
    }
}

@Composable
private fun NavItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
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
