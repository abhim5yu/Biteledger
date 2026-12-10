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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.data.TYPE_RECEIVED
import com.biteledger.app.ui.BiteViewModel
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.dateText
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.components.InitialsAvatar
import com.biteledger.app.ui.components.CleanLedgerCard
import com.biteledger.app.ui.theme.biteFieldColors

private val Green = Color(0xFF10B981)
private val Rose = Color(0xFFE11D48)

@Composable
fun FriendScreen(
    row: FriendRow,
    vm: BiteViewModel,
    onBack: () -> Unit,
    onRemoved: () -> Unit,
    onHistory: () -> Unit
) {
    val friendId = row.friend.id
    val name = displayName(row.friend.name)
    val entriesFlow = remember(friendId) { vm.entriesFor(friendId) }
    val entries by entriesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var amount by rememberSaveable { mutableStateOf("") }
    var entryType by rememberSaveable { mutableStateOf(TYPE_FOOD) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }
    val editing = entries.firstOrNull { it.id == editingId }
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(editing?.id) {
        if (editing != null) {
            amount = editing.amount.toString()
            entryType = editing.type
        }
    }

    fun submit() {
        val value = amount.toIntOrNull() ?: 0
        if (value <= 0) return
        val currentEdit = editing
        if (currentEdit != null) {
            vm.saveEdit(currentEdit, value, currentEdit.note)
        } else if (entryType == TYPE_FOOD) {
            vm.addFood(friendId, value, "Food")
        } else {
            vm.receive(friendId, value, "")
        }
        amount = ""
        editingId = null
        entryType = TYPE_FOOD
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) {
                    Text("← Back", color = scheme.onBackground, fontSize = 15.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Person details",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground
                )
            }
        }

        item {
            CleanLedgerCard(padding = 17.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(name, size = 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                        Spacer(Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (row.owed == 0) "✓" else "!",
                                color = if (row.owed == 0) Green else Rose,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(statusText(row.owed), fontSize = 13.sp, color = scheme.onSurfaceVariant)
                        }
                    }
                    Box(Modifier.width(1.dp).height(66.dp).background(scheme.outline))
                    Spacer(Modifier.width(16.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            money(row.owed),
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                        Text(
                            "Current balance",
                            fontSize = 11.sp,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            if (row.foodToday) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("✓ Added today", color = Green, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = { vm.addDailyFood(friendId) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.surface,
                        contentColor = scheme.onSurface
                    ),
                    border = BorderStroke(1.dp, scheme.outline)
                ) {
                    Text("+  ₹25 for today", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            CleanLedgerCard(padding = 16.dp) {
                Text(
                    if (editing != null) "Edit entry" else "Add entry",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(Modifier.height(13.dp))
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(scheme.background)
                        .border(1.dp, scheme.outline, RoundedCornerShape(50))
                        .padding(3.dp)
                ) {
                    EntryTypeOption(
                        label = "♨   Add food",
                        selected = entryType == TYPE_FOOD,
                        modifier = Modifier.weight(1f),
                        onClick = { if (editing == null) entryType = TYPE_FOOD }
                    )
                    EntryTypeOption(
                        label = "▣   Received",
                        selected = entryType == TYPE_RECEIVED,
                        modifier = Modifier.weight(1f),
                        onClick = { if (editing == null) entryType = TYPE_RECEIVED }
                    )
                }
                Spacer(Modifier.height(13.dp))
                Text(
                    "Amount (₹)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter(Char::isDigit) },
                        modifier = Modifier.weight(0.43f).height(58.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(15.dp),
                        colors = biteFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("0", color = scheme.onSurfaceVariant) }
                    )
                    Button(
                        onClick = { submit() },
                        enabled = amount.toIntOrNull()?.let { it > 0 } == true,
                        modifier = Modifier.weight(0.57f).height(56.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary,
                            disabledContainerColor = Color(0xFFE5E7EB),
                            disabledContentColor = Color(0xFF6B7280)
                        )
                    ) {
                        Text(
                            if (editing != null) "Save changes" else "Save entry",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
                if (editing != null) {
                    TextButton(
                        onClick = { editingId = null; amount = ""; entryType = TYPE_FOOD },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Cancel edit") }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "History",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground
                )
                Spacer(Modifier.weight(1f))
                Text("See all  ›", modifier = Modifier.clickable { onHistory() }.padding(8.dp), color = Color(0xFF6B7280), fontSize = 13.sp)
            }
        }

        if (entries.isEmpty()) {
            item {
                Text(
                    "No entries yet",
                    color = scheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }

        items(entries, key = { it.id }) { entry ->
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
                onClick = { confirmRemove = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, scheme.outline)
            ) {
                Text("♧   Remove friend", color = Rose, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            containerColor = scheme.surface,
            title = { Text("Remove $name?") },
            text = { Text("This will also delete this person's expense history.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.removeFriend(friendId)
                    confirmRemove = false
                    onRemoved()
                }) { Text("Remove", color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EntryTypeOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier.height(46.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) scheme.surfaceVariant else scheme.background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = scheme.onSurface,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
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
    CleanLedgerCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape)
                    .background(if (food) Color(0xFF18382B) else Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(if (food) "♨" else "▣", color = if (food) Green else Color(0xFF6B7280), fontSize = 20.sp)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    entry.note.ifBlank { if (food) "Food" else "Received" },
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    fontSize = 14.sp
                )
                Text(
                    "${dateText(entry.timestamp)} · ${if (food) "Food added" else "Money received"}",
                    fontSize = 12.sp,
                    color = scheme.onSurfaceVariant
                )
            }
            Text(
                (if (food) "+" else "−") + money(entry.amount),
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                fontSize = 14.sp
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onEdit) { Text("Edit") }
            TextButton(onClick = onDelete) {
                Text(if (confirmingDelete) "Sure?" else "Delete", color = if (confirmingDelete) scheme.error else scheme.onSurfaceVariant)
            }
        }
    }
}
