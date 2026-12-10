package com.biteledger.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.dateText
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.theme.Avatar
import com.biteledger.app.ui.theme.BigAmount
import com.biteledger.app.ui.theme.BiteCard
import com.biteledger.app.ui.theme.GearButton

private val Blue = Color(0xFF65C9F2)
private val Green = Color(0xFF62D99A)
private val Rose = Color(0xFFFF858B)

@Composable
fun HomeScreen(
    friends: List<FriendRow>,
    entries: List<EntryEntity>,
    total: Int,
    onAdd: (String) -> Unit,
    onQuick: (Long) -> Unit,
    onOpen: (Long) -> Unit,
    onSettings: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var showAddFriend by rememberSaveable { mutableStateOf(false) }
    val visibleFriends = when (filter) {
        "Owed" -> friends.filter { it.owed > 0 }
        "Settled" -> friends.filter { it.owed <= 0 }
        else -> friends
    }
    val friendNames = friends.associate { it.friend.id to displayName(it.friend.name) }
    val recentEntries = entries.sortedByDescending { it.timestamp }.take(3)

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "BiteLedger",
                                fontSize = 29.sp,
                                lineHeight = 35.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1).sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("♟", color = Blue, fontSize = 23.sp)
                        }
                        Text(
                            "Your shared food expenses",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { showAddFriend = true },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            "+ Add Person",
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    GearButton(onSettings)
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf("All", "Owed", "Settled").forEach { option ->
                        FilterChip(option, filter == option) { filter = option }
                    }
                }
            }

            item {
                BiteCard(padding = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Total owed to you",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            BigAmount(total)
                        }
                        Box(
                            Modifier.width(1.dp).height(74.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                        Spacer(Modifier.width(22.dp))
                        Text("▤", fontSize = 46.sp, color = Blue)
                        Text("✓", fontSize = 21.sp, color = Green)
                    }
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
                item { EmptyFriendsState(friends.isNotEmpty()) }
            } else {
                items(visibleFriends, key = { it.friend.id }) { row ->
                    val personName = displayName(row.friend.name)
                    BiteCard(padding = 14.dp, onClick = { onOpen(row.friend.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(personName, size = 48.dp)
                            Spacer(Modifier.width(13.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    personName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (row.owed > 0) "!" else "✓",
                                        color = if (row.owed > 0) Rose else Green,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        statusText(row.owed),
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (row.owed > 0) {
                                Surface(
                                    onClick = { onQuick(row.friend.id) },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        "+ ₹25",
                                        modifier = Modifier.padding(horizontal = 19.dp, vertical = 13.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { onOpen(row.friend.id) },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        "View details  ›",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                BiteCard(padding = 16.dp) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("◷", color = Blue, fontSize = 23.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Recent Activity",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.weight(1f))
                        Text("See all  ›", color = Blue, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (recentEntries.isEmpty()) {
                        Text(
                            "No recent activity yet",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    } else {
                        recentEntries.forEachIndexed { index, entry ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(42.dp).clip(CircleShape)
                                        .background(if (entry.type == TYPE_FOOD) Color(0xFF18382B) else Color(0xFF173443)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        if (entry.type == TYPE_FOOD) "♨" else "▣",
                                        color = if (entry.type == TYPE_FOOD) Green else Blue,
                                        fontSize = 20.sp
                                    )
                                }
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        entry.note.ifBlank { if (entry.type == TYPE_FOOD) "Food entry" else "Payment received" },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        "${friendNames[entry.friendId] ?: "Friend"} · ${dateText(entry.timestamp)}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    money(entry.amount),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            if (index != recentEntries.lastIndex) {
                                Box(
                                    Modifier.fillMaxWidth().height(1.dp)
                                        .background(MaterialTheme.colorScheme.outline)
                                )
                            }
                        }
                    }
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
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name)
                        name = ""
                        showAddFriend = false
                    }
                }) { Text("Add person") }
            },
            dismissButton = {
                TextButton(onClick = { showAddFriend = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 19.dp, vertical = 11.dp),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun EmptyFriendsState(hasFriends: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (hasFriends) "Nothing in this filter" else "Start your BiteLedger",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (hasFriends) "Try another filter to see your people."
            else "Add a person above to start tracking shared food expenses.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
        modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationItem("⌂", "Home", true, onHome)
            NavigationItem("♧", "People", false, onPeople)
            NavigationItem("⚙", "Settings", false, onSettings)
        }
    }
}

@Composable
private fun NavigationItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 25.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 22.sp, color = if (selected) Blue else MaterialTheme.colorScheme.onSurface)
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Blue else MaterialTheme.colorScheme.onSurface
        )
    }
}
