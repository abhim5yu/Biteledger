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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.ui.BiteViewModel
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.dateText
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.theme.AccentButton
import com.biteledger.app.ui.theme.Avatar
import com.biteledger.app.ui.theme.BigAmount
import com.biteledger.app.ui.theme.BiteCard
import com.biteledger.app.ui.theme.StatusPill
import com.biteledger.app.ui.theme.accentColor
import com.biteledger.app.ui.theme.biteFieldColors

@Composable
fun FriendScreen(
    row: FriendRow,
    vm: BiteViewModel,
    onBack: () -> Unit,
    onRemoved: () -> Unit
) {
    val friendId = row.friend.id
    val name = displayName(row.friend.name)
    val entriesFlow = remember(friendId) { vm.entriesFor(friendId) }
    val entries by entriesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }
    var confirmSettle by rememberSaveable { mutableStateOf(false) }
    val editing = entries.firstOrNull { it.id == editingId }

    LaunchedEffect(editing?.id) {
        if (editing != null) {
            amount = editing.amount.toString()
            note = editing.note
        }
    }

    // Save an edit, or add a new food / received entry.
    fun submit(type: String) {
        val value = amount.toIntOrNull() ?: 0
        if (value <= 0) return
        val e = editing
        when {
            e != null -> vm.saveEdit(e, value, note)
            type == TYPE_FOOD -> vm.addFood(friendId, value, note.ifBlank { "Food" })
            else -> vm.receive(friendId, value, note)
        }
        amount = ""
        note = ""
        editingId = null
    }

    val scheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 40.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { TextButton(onClick = onBack) { Text("← Back") } }

        item {
            BiteCard(glow = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(name)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                        Text(
                            statusText(row.owed),
                            fontSize = 13.sp,
                            color = if (row.owed != 0) accentColor() else scheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                BigAmount(row.owed)
            }
        }

        item {
            if (row.foodToday) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    StatusPill("Added today")
                }
            } else {
                AccentButton(
                    label = "+ ₹25 for today",
                    onClick = { vm.addFood(friendId) },
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp
                )
            }
        }

        item {
            BiteCard(padding = 16.dp) {
                Text(
                    if (editing != null) "Edit entry" else "Add entry",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    colors = biteFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    colors = biteFieldColors(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                if (editing != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { submit(TYPE_FOOD) },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Save", fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = {
                                editingId = null
                                amount = ""
                                note = ""
                            },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Cancel") }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { submit(TYPE_FOOD) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = scheme.surfaceVariant,
                                contentColor = scheme.onSurface
                            ),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Add food") }
                        Button(
                            onClick = { submit("received") },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Received", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        if (row.owed > 0) {
            item {
                OutlinedButton(
                    onClick = {
                        if (confirmSettle) {
                            vm.settle(friendId, row.owed)
                            confirmSettle = false
                        } else {
                            confirmSettle = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        if (confirmSettle) "Tap again to settle ${money(row.owed)}"
                        else "Settle full ${money(row.owed)}"
                    )
                }
            }
        }

        item {
            Text(
                "History",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (entries.isEmpty()) {
            item { Text("No entries yet", color = scheme.onSurfaceVariant) }
        }
        items(entries, key = { entry -> entry.id }) { entry ->
            HistoryRow(
                entry = entry,
                confirmingDelete = deletingId == entry.id,
                onEdit = { editingId = entry.id },
                onDelete = {
                    if (deletingId == entry.id) {
                        vm.deleteEntry(entry)
                        deletingId = null
                    } else {
                        deletingId = entry.id
                    }
                }
            )
        }

        item {
            OutlinedButton(
                onClick = {
                    if (confirmRemove) {
                        vm.removeFriend(friendId)
                        onRemoved()
                    } else {
                        confirmRemove = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (confirmRemove) "Tap again to remove $name" else "Remove friend")
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: EntryEntity,
    confirmingDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val food = entry.type == TYPE_FOOD
    val scheme = MaterialTheme.colorScheme
    BiteCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    entry.note.ifBlank { if (food) "Food" else "Received" },
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface
                )
                Text(
                    "${dateText(entry.timestamp)} · ${if (food) "Food added" else "Money received"}",
                    fontSize = 13.sp,
                    color = scheme.onSurfaceVariant
                )
            }
            Text(
                (if (food) "+" else "−") + money(entry.amount),
                fontWeight = FontWeight.Bold,
                color = if (food) scheme.onSurface else accentColor()
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onEdit) { Text("Edit") }
            TextButton(onClick = onDelete) {
                Text(
                    if (confirmingDelete) "Sure?" else "Delete",
                    color = if (confirmingDelete) scheme.error else scheme.onSurfaceVariant
                )
            }
        }
    }
}
