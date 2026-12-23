package com.biteledger.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.components.InitialsAvatar
import com.biteledger.app.ui.components.CleanLedgerCard

@Composable
fun PeopleScreen(
    friends: List<FriendRow>,
    onOpen: (Long) -> Unit,
    onHome: () -> Unit,
    onSettings: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("People", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
                Spacer(Modifier.height(5.dp))
                Text(
                    "Everyone you're tracking shared food expenses with.",
                    fontSize = 13.sp,
                    color = scheme.onSurfaceVariant
                )
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("All people", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
                    Spacer(Modifier.weight(1f))
                    Text("${friends.size} total", fontSize = 13.sp, color = scheme.onSurfaceVariant)
                }
            }
            if (friends.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No people yet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
                        Text("Add someone from the Home screen to get started.", color = scheme.onSurfaceVariant)
                    }
                }
            } else {
                items(friends, key = { it.friend.id }) { row ->
                    val name = displayName(row.friend.name)
                    CleanLedgerCard(padding = 15.dp, onClick = { onOpen(row.friend.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(displayName(row.friend.secondaryName?.takeIf { it.isNotBlank() } ?: row.friend.name), size = 40.dp)
                            Spacer(Modifier.width(13.dp))
                            Column(Modifier.weight(1f)) {
                                Text(displayName(row.friend.secondaryName?.takeIf { it.isNotBlank() } ?: row.friend.name), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                                if (!row.friend.secondaryName.isNullOrBlank()) {
                                    Text(name, fontSize = 12.sp, color = scheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(if (row.owed < 0) "${statusText(row.owed)} · ${row.advanceDays} days remaining" else statusText(row.owed), fontSize = 13.sp, color = scheme.onSurfaceVariant)
                            }
                            Text(
                                money(kotlin.math.abs(row.owed)),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Icon(Icons.Filled.ArrowForward, contentDescription = "Open person", tint = scheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
