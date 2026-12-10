package com.biteledger.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.dateText
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.theme.BiteCard

private val HistoryBlue = Color(0xFF65C9F2)
private val HistoryGreen = Color(0xFF62D99A)

@Composable
fun HistoryScreen(
    entries: List<EntryEntity>,
    friends: List<FriendRow>,
    onHome: () -> Unit,
    onPeople: () -> Unit,
    onSettings: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val names = friends.associate { it.friend.id to displayName(it.friend.name) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 22.dp),
            contentPadding = PaddingValues(top = 28.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("History", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
                Spacer(Modifier.height(5.dp))
                Text("All recorded food entries and payments.", fontSize = 14.sp, color = scheme.onSurfaceVariant)
            }
            if (entries.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No activity yet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
                        Text("Your entries will appear here.", color = scheme.onSurfaceVariant)
                    }
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    val food = entry.type == TYPE_FOOD
                    BiteCard(padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(44.dp).clip(CircleShape)
                                    .background(if (food) Color(0xFF18382B) else Color(0xFF173443)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (food) "♨" else "▣",
                                    color = if (food) HistoryGreen else HistoryBlue,
                                    fontSize = 20.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    entry.note.ifBlank { if (food) "Food entry" else "Payment received" },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scheme.onSurface
                                )
                                Text(
                                    "${names[entry.friendId] ?: "Friend"} · ${dateText(entry.timestamp)}",
                                    fontSize = 12.sp,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    (if (food) "+" else "−") + money(entry.amount),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                                Text(
                                    if (food) "Food added" else "Received",
                                    fontSize = 11.sp,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        AppBottomNavigation(
            modifier = Modifier.align(Alignment.BottomCenter),
            selected = "History",
            onHome = onHome,
            onPeople = onPeople,
            onSettings = onSettings
        )
    }
}
