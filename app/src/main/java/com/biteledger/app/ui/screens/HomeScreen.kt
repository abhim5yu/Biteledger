package com.biteledger.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.biteledger.app.ui.theme.BiteInputBar
import com.biteledger.app.ui.theme.BiteTitle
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
    val submit = {
        if (name.isNotBlank()) {
            onAdd(name)
            name = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 40.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BiteTitle()
                GearButton(onSettings)
            }
        }
        item {
            BiteCard(glow = true) {
                Text(
                    "Total owed to you",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                BigAmount(total)
            }
        }
        item {
            BiteInputBar(
                value = name,
                onValueChange = { name = it },
                placeholder = "Friend's name",
                actionLabel = "Add",
                onSubmit = { submit() },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
        }
        if (friends.isEmpty()) {
            item {
                Text(
                    "Add your first friend above",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        items(friends, key = { row -> row.friend.id }) { row ->
            FriendItem(row, onQuick, onOpen)
        }
    }
}

@Composable
private fun FriendItem(row: FriendRow, onQuick: (Long) -> Unit, onOpen: (Long) -> Unit) {
    val name = displayName(row.friend.name)
    val statusColor =
        if (row.owed != 0) accentColor() else MaterialTheme.colorScheme.onSurfaceVariant
    BiteCard(onClick = { onOpen(row.friend.id) }, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(statusText(row.owed), fontSize = 13.sp, color = statusColor)
            }
            Spacer(Modifier.width(8.dp))
            if (row.foodToday) {
                StatusPill("Added today")
            } else {
                AccentButton("+ ₹25", onClick = { onQuick(row.friend.id) })
            }
        }
    }
}
