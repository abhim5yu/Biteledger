package com.biteledger.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.theme.AccentButton
import com.biteledger.app.ui.theme.Avatar
import com.biteledger.app.ui.theme.BigAmount
import com.biteledger.app.ui.theme.BiteCard
import com.biteledger.app.ui.theme.GearButton
import com.biteledger.app.ui.theme.StatusPill
import com.biteledger.app.ui.theme.accentColor

@Composable
fun HomeScreen(
    friends: List<FriendRow>,
    total: Int,
    onAdd: (String) -> Unit,
    onQuick: (Long) -> Unit,
    onOpen: (Long) -> Unit,
    onSettings: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var showAddFriend by rememberSaveable { mutableStateOf(false) }
    val submit = {
        if (name.isNotBlank()) {
            onAdd(name)
            name = ""
            showAddFriend = false
        }
    }
    val visibleFriends = when (filter) {
        "Owed" -> friends.filter { it.owed > 0 }
        "Settled" -> friends.filter { it.owed <= 0 }
        else -> friends
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "BiteLedger",
                            fontSize = 30.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-1.1).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "Your shared food expenses",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { showAddFriend = true },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                "+ Add",
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        GearButton(onSettings)
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("All", "Owed", "Settled").forEach { option ->
                        FilterChip(
                            label = option,
                            selected = filter == option,
                            onClick = { filter = option }
                        )
                    }
                }
            }

            item {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        "Total owed to you",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    BigAmount(total)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Your people",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "${visibleFriends.size} people",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (visibleFriends.isEmpty()) {
                item {
                    EmptyFriendsState(
                        hasFriends = friends.isNotEmpty(),
                        filter = filter
                    )
                }
            } else {
                items(visibleFriends, key = { row -> row.friend.id }) { row ->
                    FriendItem(row, onQuick, onOpen)
                }
            }
        }

        BottomNavigation(
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = { filter = "All" },
            onPeople = { filter = "Owed" },
            onSettings = onSettings
        )
    }

    if (showAddFriend) {
        AlertDialog(
            onDismissRequest = { showAddFriend = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Add a friend") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Friend's name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            },
            confirmButton = {
                TextButton(onClick = { submit() }) { Text("Add friend") }
            },
            dismissButton = {
                TextButton(onClick = { showAddFriend = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(13.dp)
    val border = if (selected) MaterialTheme.colorScheme.onBackground
        else MaterialTheme.colorScheme.outline
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.background,
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            border
        )
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun EmptyFriendsState(hasFriends: Boolean, filter: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 30.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(30.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (hasFriends) "✓" else "₹",
                fontSize = 42.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor()
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            if (hasFriends) "Nothing in this filter" else "Start your BiteLedger",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (hasFriends) "Try another filter to see your people."
            else "Add a friend above to start tracking shared food expenses.",
            modifier = Modifier.padding(horizontal = 18.dp),
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FriendItem(row: FriendRow, onQuick: (Long) -> Unit, onOpen: (Long) -> Unit) {
    val name = displayName(row.friend.name)
    val statusColor =
        if (row.owed != 0) accentColor() else MaterialTheme.colorScheme.onSurfaceVariant
    BiteCard(
        onClick = { onOpen(row.friend.id) },
        padding = 15.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name, size = 44.dp)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(statusText(row.owed), fontSize = 13.sp, color = statusColor)
            }
            Spacer(Modifier.width(8.dp))
            if (row.foodToday) {
                StatusPill("Added today")
            } else {
                AccentButton("+ ₹25", onClick = { onQuick(row.friend.id) }, height = 48.dp)
            }
        }
    }
}

@Composable
private fun BottomNavigation(
    modifier: Modifier = Modifier,
    onHome: () -> Unit,
    onPeople: () -> Unit,
    onSettings: () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationItem("⌂", "Home", selected = true, onClick = onHome)
            NavigationItem("♧", "People", selected = false, onClick = onPeople)
            NavigationItem("⚙", "Settings", selected = false, onClick = onSettings)
        }
    }
}

@Composable
private fun NavigationItem(
    icon: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            icon,
            fontSize = 21.sp,
            lineHeight = 23.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
