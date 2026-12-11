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
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val Green = Color(0xFF737373)
private val Rose = Color(0xFF737373)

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
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var displayedMonth by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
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
                            Text(if (row.owed < 0) "${statusText(row.owed)} · ${row.advanceDays} days remaining" else statusText(row.owed), fontSize = 13.sp, color = scheme.onSurfaceVariant)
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
                        shape = RoundedCornerShape(20.dp),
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
            val month = YearMonth.parse(displayedMonth)
            val selected = LocalDate.parse(selectedDate)
            val foodDates = entries.filter { it.type == TYPE_FOOD }.map {
                java.time.Instant.ofEpochMilli(it.timestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            }.toSet()
            CleanLedgerCard(padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Monthly calendar", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { displayedMonth = month.minusMonths(1).toString() }) { Text("‹") }
                    Text(month.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()) + " " + month.year, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                    TextButton(onClick = { displayedMonth = month.plusMonths(1).toString() }) { Text("›") }
                }
                Row(Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(label, color = scheme.onSurfaceVariant, fontSize = 12.sp) }
                    }
                }
                val offset = month.atDay(1).dayOfWeek.value - 1
                val cells = ((offset + month.lengthOfMonth() + 6) / 7) * 7
                for (week in 0 until cells / 7) {
                    Row(Modifier.fillMaxWidth()) {
                        for (column in 0..6) {
                            val day = week * 7 + column - offset + 1
                            if (day in 1..month.lengthOfMonth()) {
                                val date = month.atDay(day)
                                val marked = date in foodDates
                                val isSelected = date == selected
                                Box(Modifier.weight(1f).padding(vertical = 3.dp).size(38.dp).clip(CircleShape)
                                    .background(if (marked) scheme.onSurface else if (isSelected) scheme.surfaceVariant else Color.Transparent)
                                    .clickable { selectedDate = date.toString() }, contentAlignment = Alignment.Center) {
                                    Text("$day", color = if (marked) scheme.surface else scheme.onSurface, fontWeight = if (isSelected || marked) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                }
                            } else Spacer(Modifier.weight(1f).size(38.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Selected: " + selected.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy")), color = scheme.onSurfaceVariant, fontSize = 13.sp)
                val dayEntries = entries.filter {
                    java.time.Instant.ofEpochMilli(it.timestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == selected
                }
                if (dayEntries.isEmpty()) Text("No entries on this date", color = scheme.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                else dayEntries.forEach { entry ->
                    HistoryRow(entry, deletingId == entry.id,
                        onEdit = { editingId = entry.id },
                        onDelete = { if (deletingId == entry.id) { vm.deleteEntry(entry); deletingId = null } else deletingId = entry.id })
                }
                OutlinedButton(onClick = { vm.addFoodOnDate(friendId, selected) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(50), border = BorderStroke(1.dp, scheme.outline)) {
                    Text("+ ₹25 for selected date", color = scheme.onSurface)
                }
            }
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
                    .background(scheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(if (food) "♨" else "▣", color = scheme.onSurfaceVariant, fontSize = 20.sp)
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
