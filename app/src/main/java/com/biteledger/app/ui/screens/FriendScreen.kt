package com.biteledger.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import com.biteledger.app.ui.initials
import com.biteledger.app.ui.money
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.theme.M3Type
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/** Monochrome palette for Person details. Matches the app-wide scheme in Theme.kt. */
private data class PersonColors(
    val background: Color,
    val containerLow: Color,
    val container: Color,
    val containerHigh: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondaryContainer: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val badgeText: Color,
    val monthLabel: Color
)



/** Expressive scalloped "cookie" shape with [lobes] rounded lobes. */
private class CookieShape(private val lobes: Int = 8) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = minOf(cx, cy)
        val steps = 360
        val path = Path()
        for (i in 0..steps) {
            val t = (i.toDouble() / steps) * 2.0 * Math.PI
            val r = radius * (0.88f + 0.12f * cos(lobes * t).toFloat())
            val x = cx + r * cos(t).toFloat()
            val y = cy + r * sin(t).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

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
    var showPayment by rememberSaveable { mutableStateOf(false) }
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }
    var editDetailsOpen by rememberSaveable { mutableStateOf(false) }
    var editOriginalName by rememberSaveable { mutableStateOf(row.friend.name) }
    var editSecondaryName by rememberSaveable { mutableStateOf(row.friend.secondaryName.orEmpty()) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var displayedMonth by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    val editing = entries.firstOrNull { it.id == editingId }
    val scheme = MaterialTheme.colorScheme
    val pc = PersonColors(
        background = scheme.background,
        containerLow = scheme.surfaceContainerLow,
        container = scheme.surfaceContainer,
        containerHigh = scheme.surfaceContainerHigh,
        primary = scheme.primary,
        onPrimary = scheme.onPrimary,
        secondaryContainer = scheme.secondaryContainer,
        onSurface = scheme.onSurface,
        onSurfaceVariant = scheme.onSurfaceVariant,
        outline = scheme.outline,
        badgeText = scheme.onSurfaceVariant,
        monthLabel = scheme.onSurface
    )

    LaunchedEffect(editing?.id) {
        if (editing != null) {
            amount = editing.amount.toString()
        }
    }

    fun closePayment() {
        showPayment = false
        editingId = null
        amount = ""
    }

    fun submit() {
        val value = amount.toIntOrNull() ?: 0
        if (value <= 0) return
        val currentEdit = editing
        if (currentEdit != null) {
            vm.saveEdit(currentEdit, value, currentEdit.note)
        } else {
            vm.receive(friendId, value, "")
        }
        closePayment()
    }

    val zone = ZoneId.systemDefault()
    fun EntryEntity.day(): LocalDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()

    Column(
        Modifier
            .fillMaxSize()
            .background(pc.background)
            .statusBarsPadding()
    ) {
        // Top app bar (64dp)
        Row(
            Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                description = "Back",
                size = 40.dp,
                container = pc.containerHigh,
                tint = pc.onSurface,
                onClick = onBack
            )
            Text(
                "Person details",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = M3Type.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium),
                color = pc.onSurface
            )
            Box {
                CircleIconButton(
                    icon = Icons.Rounded.MoreVert,
                    description = "More options",
                    size = 40.dp,
                    container = pc.containerHigh,
                    tint = pc.onSurface,
                    onClick = { menuOpen = true }
                )
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit names") },
                        onClick = {
                            menuOpen = false
                            editOriginalName = row.friend.name
                            editSecondaryName = row.friend.secondaryName.orEmpty()
                            editDetailsOpen = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Remove friend", color = scheme.error) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = scheme.error) },
                        onClick = { menuOpen = false; confirmRemove = true }
                    )
                }
            }
        }

        // Contact header. Pinned under the top bar so the list can never slice through the avatar.
        Column(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(84.dp).clip(CookieShape(8)).background(pc.containerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    initials(name),
                    style = M3Type.headlineSmall.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
                    color = pc.primary
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                name,
                style = M3Type.headlineMedium.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                color = pc.primary
            )
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.clip(CircleShape).background(pc.container)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    when {
                        row.owed == 0 -> "✓ ${statusText(row.owed)}"
                        row.owed < 0 -> "${statusText(row.owed)} · ${row.advanceDays} days remaining"
                        else -> statusText(row.owed)
                    },
                    style = M3Type.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    color = pc.badgeText
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Balance card
            item {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(pc.container).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(pc.containerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = pc.onSurface, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Current balance", style = M3Type.bodyMedium.copy(fontSize = 14.sp), color = pc.onSurfaceVariant)
                        Text(
                            money(row.owed),
                            style = M3Type.displaySmall.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = pc.primary
                        )
                    }
                }
            }

            // Action row
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { showPayment = true },
                        modifier = Modifier.weight(1.1f).height(56.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = pc.primary, contentColor = pc.onPrimary)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add payment", style = M3Type.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold), maxLines = 1)
                    }
                    Button(
                        onClick = { vm.toggleDailyFood(friendId) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (row.foodToday) pc.containerLow else pc.containerHigh,
                            contentColor = if (row.foodToday) pc.onSurfaceVariant else pc.onSurface
                        )
                    ) {
                        Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (row.foodToday) "Added today · Undo" else "₹25 for today",
                            style = M3Type.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                            maxLines = 1
                        )
                    }
                }
            }

            // Monthly calendar
            item {
                val month = YearMonth.parse(displayedMonth)
                val selected = LocalDate.parse(selectedDate)
                val today = LocalDate.now()
                val foodDates = entries.filter { it.type == TYPE_FOOD }.map { it.day() }.toSet()
                val receivedDates = entries.filter { it.type == TYPE_RECEIVED }.map { it.day() }.toSet()
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(pc.containerLow).padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = pc.onSurface, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Monthly calendar",
                            style = M3Type.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                            color = pc.onSurface
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircleIconButton(
                            icon = Icons.Rounded.ChevronLeft,
                            description = "Previous month",
                            size = 36.dp,
                            container = pc.containerHigh,
                            tint = pc.onSurface,
                            onClick = { displayedMonth = month.minusMonths(1).toString() }
                        )
                        Text(
                            month.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()) + " " + month.year,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = M3Type.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                            color = pc.monthLabel
                        )
                        CircleIconButton(
                            icon = Icons.Rounded.ChevronRight,
                            description = "Next month",
                            size = 36.dp,
                            container = pc.containerHigh,
                            tint = pc.onSurface,
                            onClick = { displayedMonth = month.plusMonths(1).toString() }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth()) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(label, style = M3Type.labelMedium, color = pc.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    val offset = month.atDay(1).dayOfWeek.value - 1
                    val length = month.lengthOfMonth()
                    val cells = ((offset + length + 6) / 7) * 7
                    for (week in 0 until cells / 7) {
                        Row(Modifier.fillMaxWidth()) {
                            for (column in 0..6) {
                                val day = week * 7 + column - offset + 1
                                if (day in 1..length) {
                                    val date = month.atDay(day)
                                    val marked = date in foodDates
                                    DayCell(
                                        day = day,
                                        marked = marked,
                                        leftLink = marked && column > 0 && day > 1 && date.minusDays(1) in foodDates,
                                        rightLink = marked && column < 6 && day < length && date.plusDays(1) in foodDates,
                                        isToday = date == today,
                                        isSelected = date == selected,
                                        hasDot = date in receivedDates,
                                        pc = pc,
                                        onClick = { selectedDate = date.toString() }
                                    )
                                } else {
                                    Spacer(Modifier.weight(1f).height(40.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Payment due / selected-date card
            item {
                val selected = LocalDate.parse(selectedDate)
                val dayEntries = entries.filter { it.day() == selected }
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(pc.container)
                        .clickable(role = Role.Button, onClick = onHistory)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = pc.monthLabel, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Payment due • " + selected.format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                            style = M3Type.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                            color = pc.onSurface
                        )
                        Text(
                            if (dayEntries.isEmpty()) "No entries on this date"
                            else "${dayEntries.size} ${if (dayEntries.size == 1) "entry" else "entries"} on this date",
                            style = M3Type.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal),
                            color = pc.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = pc.onSurfaceVariant)
                }
            }

            // Entries on the selected date (edit / delete)
            val selectedDay = LocalDate.parse(selectedDate)
            val selectedEntries = entries.filter { it.day() == selectedDay }
            if (selectedEntries.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        selectedEntries.forEachIndexed { index, entry ->
                            val outer = 20.dp
                            val inner = 4.dp
                            val top = if (index == 0) outer else inner
                            val bottom = if (index == selectedEntries.lastIndex) outer else inner
                            EntryRow(
                                entry = entry,
                                confirmingDelete = deletingId == entry.id,
                                shape = RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
                                pc = pc,
                                errorColor = scheme.error,
                                onEdit = { editingId = entry.id },
                                onDelete = {
                                    if (deletingId == entry.id) {
                                        vm.deleteEntry(entry)
                                        deletingId = null
                                    } else deletingId = entry.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPayment || editing != null) {
        val valid = amount.toIntOrNull()?.let { it > 0 } == true
        AlertDialog(
            onDismissRequest = { closePayment() },
            containerColor = pc.container,
            titleContentColor = pc.onSurface,
            textContentColor = pc.onSurface,
            title = {
                Text(
                    when {
                        editing?.type == TYPE_FOOD -> "Edit food entry"
                        editing != null -> "Edit payment"
                        else -> "Add payment"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter(Char::isDigit) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = pc.onSurface,
                        unfocusedTextColor = pc.onSurface,
                        focusedBorderColor = pc.primary,
                        unfocusedBorderColor = pc.outline,
                        focusedLabelColor = pc.onSurface,
                        unfocusedLabelColor = pc.onSurfaceVariant,
                        cursorColor = pc.primary
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { submit() }, enabled = valid) {
                    Text(if (editing != null) "Save changes" else "Save entry", color = if (valid) pc.primary else pc.onSurfaceVariant)
                }
            },
            dismissButton = {
                TextButton(onClick = { closePayment() }) { Text("Cancel", color = pc.onSurfaceVariant) }
            }
        )
    }

    if (editDetailsOpen) {
        AlertDialog(
            onDismissRequest = { editDetailsOpen = false },
            containerColor = pc.container,
            titleContentColor = pc.onSurface,
            textContentColor = pc.onSurfaceVariant,
            title = { Text("Edit person") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editOriginalName,
                        onValueChange = { editOriginalName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Original name") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                    OutlinedTextField(
                        value = editSecondaryName,
                        onValueChange = { editSecondaryName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Display name (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.updateFriendDetails(friendId, editOriginalName, editSecondaryName)
                        editDetailsOpen = false
                    },
                    enabled = editOriginalName.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editDetailsOpen = false }) { Text("Cancel") }
            }
        )
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            containerColor = pc.container,
            titleContentColor = pc.onSurface,
            textContentColor = pc.onSurfaceVariant,
            title = { Text("Remove $name?") },
            text = { Text("This will also delete this person's expense history.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.removeFriend(friendId)
                    confirmRemove = false
                    onRemoved()
                }) { Text("Remove", color = scheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text("Cancel", color = pc.onSurfaceVariant) }
            }
        )
    }
}

@Composable
private fun CircleIconButton(
    icon: ImageVector,
    description: String,
    size: Dp,
    container: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(size).clip(CircleShape).background(container)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
    }
}

/**
 * One calendar day. Consecutive food days form a range: stadium end caps joined by a
 * continuous bridge track. Today gets a 1.5dp outline ring; days with a received payment get a dot.
 */
@Composable
private fun RowScope.DayCell(
    day: Int,
    marked: Boolean,
    leftLink: Boolean,
    rightLink: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    hasDot: Boolean,
    pc: PersonColors,
    onClick: () -> Unit
) {
    val middle = marked && leftLink && rightLink
    val cap = marked && !middle
    Box(
        Modifier.weight(1f).height(40.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (leftLink || rightLink) {
            Row(Modifier.fillMaxSize().padding(vertical = 1.dp)) {
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .background(if (leftLink) pc.secondaryContainer else Color.Transparent)
                )
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .background(if (rightLink) pc.secondaryContainer else Color.Transparent)
                )
            }
        }
        Box(
            Modifier.size(38.dp).clip(CircleShape)
                .background(
                    when {
                        cap -> pc.primary
                        isSelected && !marked -> pc.containerHigh
                        else -> Color.Transparent
                    }
                )
                .then(
                    if (isToday && !marked) Modifier.border(1.5.dp, pc.outline, CircleShape) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$day",
                style = M3Type.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = if (marked || isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontFeatureSettings = "tnum"
                ),
                color = if (cap) pc.onPrimary else pc.onSurface
            )
            if (hasDot) {
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp).size(4.dp)
                        .clip(CircleShape).background(pc.onSurfaceVariant)
                )
            }
        }
    }
}

@Composable
private fun EntryRow(
    entry: EntryEntity,
    confirmingDelete: Boolean,
    shape: RoundedCornerShape,
    pc: PersonColors,
    errorColor: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val food = entry.type == TYPE_FOOD
    Column(Modifier.fillMaxWidth().clip(shape).background(pc.container).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(pc.containerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (food) Icons.Rounded.Restaurant else Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = pc.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    entry.note.ifBlank { if (food) "Food" else "Received" },
                    style = M3Type.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = pc.onSurface
                )
                Text(
                    "${dateText(entry.timestamp)} · ${if (food) "Food added" else "Money received"}",
                    style = M3Type.bodySmall,
                    color = pc.onSurfaceVariant
                )
            }
            Text(
                (if (food) "+" else "−") + money(entry.amount),
                style = M3Type.titleSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                color = pc.onSurface
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onEdit) { Text("Edit", color = pc.onSurface) }
            TextButton(onClick = onDelete) {
                Text(
                    if (confirmingDelete) "Sure?" else "Delete",
                    color = if (confirmingDelete) errorColor else pc.onSurfaceVariant
                )
            }
        }
    }
}
