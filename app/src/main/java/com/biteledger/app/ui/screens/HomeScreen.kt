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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material3.Icon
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
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.relativeDateText
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.components.InitialsAvatar
import com.biteledger.app.ui.theme.BigAmount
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

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            
                        }
                        Text(
                            "Shared meal & food splits",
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
                            "+ Add person",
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
                        "People",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "${visibleFriends.size} total",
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
                        color = MaterialTheme.colorScheme.surface,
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
                                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = muted, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        if (row.owed < 0) "${statusText(row.owed)} · ${row.advanceDays} days remaining" else statusText(row.owed),
                                        fontSize = 13.sp,
                                        color = muted
                                    )
                                }
                            }
                            Surface(
                                onClick = { if (!row.foodToday) onQuick(row.friend.id) },
                                enabled = !row.foodToday,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                color = if (row.foodToday) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (row.foodToday) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = positive, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Added", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text("Add expense", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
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
                        Text(
                            "Recent activity",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.weight(1f))
                        Row(Modifier.clip(CircleShape).clickable { onHistory() }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("See all", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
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
                                    Icon(Icons.Filled.Fastfood, contentDescription = null, tint = muted, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        entry.note.takeIf { it.isNotBlank() && it != "Food" } ?: if (entry.type == TYPE_FOOD) "Lunch split" else "Payment received",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        "${friendNames[entry.friendId] ?: "Friend"} · ${relativeDateText(entry.timestamp)}",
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
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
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
