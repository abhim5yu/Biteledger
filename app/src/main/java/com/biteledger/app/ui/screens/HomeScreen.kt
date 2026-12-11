package com.biteledger.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
import com.biteledger.app.ui.components.InitialsAvatar
import com.biteledger.app.ui.theme.BigAmount
import com.biteledger.app.ui.theme.destructiveColor
import com.biteledger.app.ui.theme.positiveColor
import com.biteledger.app.ui.components.CleanLedgerCard

@Composable
fun HomeScreen(
    friends: List<FriendRow>,
    entries: List<EntryEntity>,
    total: Int,
    onAdd: (String) -> Unit,
    onQuick: (Long) -> Unit,
    onOpen: (Long) -> Unit,
    onPeople: () -> Unit,
    onHistory: () -> Unit,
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
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val positive = positiveColor()
    val negative = destructiveColor()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "BiteLedger",
                                fontSize = 24.sp,
                                lineHeight = 30.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1).sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("♟", color = muted, fontSize = 23.sp)
                        }
                        Text(
                            "Your shared food expenses",
                            fontSize = 13.sp,
                            color = muted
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
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf("All", "Owed", "Settled").forEach { option ->
                        com.biteledger.app.ui.components.CleanFilterPill(
                            label = option,
                            selected = filter == option,
                            onClick = { filter = option }
                        )
                    }
                }
            }

            item {
                CleanLedgerCard(padding = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Total owed to you",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = muted
                            )
                            BigAmount(total)
                        }
                        Box(
                            Modifier.width(1.dp).height(74.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                        Spacer(Modifier.width(22.dp))
                        Text("▤", fontSize = 38.sp, color = muted)
                        Text("✓", fontSize = 21.sp, color = positive)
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
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "${visibleFriends.size} people",
                        fontSize = 13.sp,
                        color = muted
                    )
                }
            }

            if (visibleFriends.isEmpty()) {
                item { EmptyFriendsState(friends.isNotEmpty()) }
            } else {
                items(visibleFriends, key = { it.friend.id }) { row ->
                    val personName = displayName(row.friend.name)
                    Surface(
                        onClick = { onOpen(row.friend.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = personBarColor(
                            row.friend.id,
                            MaterialTheme.colorScheme.background.luminance() < 0.5f
                        ),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(personName, size = 40.dp)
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
                                        color = if (row.owed > 0) negative else positive,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        if (row.owed < 0) "${statusText(row.owed)} · ${row.advanceDays} days remaining" else statusText(row.owed),
                                        fontSize = 13.sp,
                                        color = muted
                                    )
                                }
                            }
                            if (row.foodToday) {
                                Text(
                                    "✓ Added today",
                                    color = positive,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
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
                            }
                        }
                        }
                    }
                }
            }

            item {
                CleanLedgerCard(padding = 16.dp) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("◷", color = muted, fontSize = 23.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Recent Activity",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "See all  ›",
                            modifier = Modifier.clickable { onHistory() }.padding(8.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    if (recentEntries.isEmpty()) {
                        Text(
                            "No recent activity yet",
                            color = muted,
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
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        if (entry.type == TYPE_FOOD) "♨" else "▣",
                                        color = muted,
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
                                        color = muted,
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


private fun personBarColor(id: Long, dark: Boolean): Color {
    val colors = if (dark) listOf(
        Color(0xFF382626), Color(0xFF392F22), Color(0xFF30351F),
        Color(0xFF203530), Color(0xFF24303D), Color(0xFF32283B),
        Color(0xFF3A2933)
    ) else listOf(
        Color(0xFFF2E4E4), Color(0xFFF2EADB), Color(0xFFECEEDF),
        Color(0xFFDDECE8), Color(0xFFE1EAF3), Color(0xFFECE3F1),
        Color(0xFFF1E2E9)
    )
    return colors[Math.floorMod(id, colors.size.toLong()).toInt()]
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
