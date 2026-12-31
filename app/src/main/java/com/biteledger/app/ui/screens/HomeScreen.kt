package com.biteledger.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.data.EntryEntity
import com.biteledger.app.data.TYPE_FOOD
import com.biteledger.app.ui.FriendRow
import com.biteledger.app.ui.components.InitialsAvatar
import com.biteledger.app.ui.displayName
import com.biteledger.app.ui.money
import com.biteledger.app.ui.orderDailyGroups
import com.biteledger.app.ui.relativeDateText
import com.biteledger.app.ui.statusText
import com.biteledger.app.ui.theme.M3Type
import com.biteledger.app.ui.theme.biteColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Material 3 Expressive segmented stack: 20dp outer corners, 4dp inner corners. */
private fun segmentShape(index: Int, count: Int): RoundedCornerShape {
    val outer = 20.dp
    val inner = 4.dp
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    friends: List<FriendRow>,
    entries: List<EntryEntity>,
    total: Int,
    onAdd: (String, String) -> Unit,
    onQuick: (Long) -> Unit,
    onOpen: (Long) -> Unit,
    onPeople: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var secondaryName by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAddFriend by rememberSaveable { mutableStateOf(false) }
    val filteredFriends = when (filter) {
        "Owed" -> friends.filter { it.owed > 0 }
        "Settled" -> friends.filter { it.owed <= 0 }
        else -> friends
    }.filter { row ->
        val query = searchQuery.trim()
        query.isBlank() || displayName(row.friend.name).contains(query, ignoreCase = true) ||
            row.friend.secondaryName?.let { displayName(it).contains(query, ignoreCase = true) } == true
    }
    val (addedToday, notAddedToday) = orderDailyGroups(filteredFriends)
    val visibleCount = filteredFriends.size
    val friendNames = friends.associate { it.friend.id to displayName(it.friend.name) }
    val recentEntries = entries.sortedByDescending { it.timestamp }.take(2)
    val scheme = MaterialTheme.colorScheme
    val semantic = biteColors()
    val muted = scheme.onSurfaceVariant

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                windowInsets = WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.background,
                    scrolledContainerColor = scheme.background,
                    titleContentColor = scheme.onBackground
                ),
                title = {
                    Text(
                        "BiteLedger",
                        style = M3Type.headlineMedium.copy(fontWeight = FontWeight.Medium)
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            searchExpanded = !searchExpanded
                            if (!searchExpanded) searchQuery = ""
                        },
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = semantic.buttonTonalContainer,
                            contentColor = semantic.buttonTonalContent
                        )
                    ) {
                        Icon(
                            if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = if (searchExpanded) "Close search" else "Search people"
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 176.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AnimatedVisibility(
                        visible = searchExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth().animateContentSize(),
                            singleLine = true,
                            placeholder = { Text("Search people") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            }
                        )
                    }
                }

                // Filter chips
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Owed", "Settled").forEach { option ->
                            FilterChip(
                                selected = filter == option,
                                onClick = { filter = option },
                                label = { Text(option) },
                                leadingIcon = if (filter == option) {
                                    {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else null,
                                shape = RoundedCornerShape(8.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = semantic.chipSelectedContainer,
                                    selectedLabelColor = semantic.chipSelectedContent,
                                    selectedLeadingIconColor = semantic.chipSelectedContent
                                )
                            )
                        }
                    }
                }

                // Hero summary card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = semantic.heroContainer,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp)) {
                            val zone = ZoneId.systemDefault()
                            val today = LocalDate.now(zone)
                            val todayFoodTotal = entries
                                .filter { entry ->
                                    entry.type == TYPE_FOOD &&
                                        Instant.ofEpochMilli(entry.timestamp).atZone(zone).toLocalDate() == today
                                }
                                .sumOf { it.amount }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Total owed to you",
                                        style = M3Type.labelLarge,
                                        color = muted
                                    )
                                    Text(
                                        "₹${com.biteledger.app.ui.amountText(total)}",
                                        modifier = Modifier.animateContentSize(),
                                        style = M3Type.displayLarge.copy(
                                            fontSize = 32.sp,
                                            lineHeight = 40.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = semantic.owedAccent,
                                        maxLines = 1
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Total amount today",
                                        style = M3Type.labelLarge,
                                        color = muted
                                    )
                                    Text(
                                        "₹${com.biteledger.app.ui.amountText(todayFoodTotal)}",
                                        modifier = Modifier.animateContentSize(),
                                        style = M3Type.displayLarge.copy(
                                            fontSize = 32.sp,
                                            lineHeight = 40.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = semantic.heroOnContainer,
                                        maxLines = 1
                                    )
                                }
                            }
                            TextButton(
                                onClick = onHistory,
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = semantic.heroOnContainer)
                            ) {
                                Text("View activity", style = M3Type.labelLarge)
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // People header
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "People",
                            style = M3Type.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = scheme.onSurface
                        )
                        Text(
                            "${addedToday.size}/$visibleCount",
                            style = M3Type.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = muted
                        )
                    }
                }

                if (filteredFriends.isEmpty()) {
                    item {
                        EmptyFriendsState(
                            hasFriends = friends.isNotEmpty(),
                            searching = searchQuery.isNotBlank()
                        )
                    }
                } else {
                    if (addedToday.isNotEmpty()) {
                        item { DailyGroupHeader("Added today") }
                        items(addedToday, key = { it.friend.id }) { row ->
                            HomeFriendItem(row = row, onQuick = onQuick, onOpen = onOpen, modifier = Modifier.animateItem())
                        }
                    }
                    if (notAddedToday.isNotEmpty()) {
                        item { DailyGroupHeader("Not added today") }
                        items(notAddedToday, key = { it.friend.id }) { row ->
                            HomeFriendItem(row = row, onQuick = onQuick, onOpen = onOpen, modifier = Modifier.animateItem())
                        }
                    }
                }

                // Add person is part of the scroll content, never an overlay on a person card.
                item {
                    FilledTonalButton(
                        onClick = { showAddFriend = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = semantic.chipSelectedContainer,
                            contentColor = semantic.chipSelectedContent
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add person", style = M3Type.labelLarge)
                    }
                }

                // Recent activity header
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Recent activity",
                            style = M3Type.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = scheme.onSurface
                        )
                        TextButton(
                            onClick = onHistory,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = semantic.owedAccent)
                        ) {
                            Text("See all", style = M3Type.labelLarge)
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Recent activity list (2 items on Home)
                if (recentEntries.isEmpty()) {
                    item {
                        Text(
                            "No recent activity yet",
                            style = M3Type.bodyMedium,
                            color = muted
                        )
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            recentEntries.forEachIndexed { index, entry ->
                                val isExpense = entry.type == TYPE_FOOD
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = segmentShape(index, recentEntries.size),
                                    color = scheme.surfaceContainer,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp
                                ) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 68.dp)
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isExpense) semantic.avatarContainer
                                                    else semantic.chipSelectedContainer
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                if (isExpense) Icons.Rounded.Restaurant else Icons.Rounded.ArrowDownward,
                                                contentDescription = if (isExpense) "Expense" else "Payment received",
                                                tint = if (isExpense) semantic.avatarText else semantic.owedAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                entry.note.takeIf { it.isNotBlank() && it != "Food" }
                                                    ?: if (isExpense) "Lunch split" else "Payment received",
                                                style = M3Type.titleMedium,
                                                color = scheme.onSurface,
                                                maxLines = 1
                                            )
                                            Text(
                                                "${friendNames[entry.friendId] ?: "Friend"} · ${relativeDateText(entry.timestamp)}",
                                                style = M3Type.bodySmall,
                                                color = muted
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            money(entry.amount),
                                            style = M3Type.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = scheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    }

    if (showAddFriend) {
        AlertDialog(
            onDismissRequest = { showAddFriend = false; name = ""; secondaryName = "" },
            containerColor = scheme.surface,
            title = { Text("Add a friend") },
            text = {
                // AlertDialog's text slot stacks multiple direct children in one Box.
                // Keep both fields in a Column so they receive separate vertical space.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Friend's name") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                    OutlinedTextField(
                        value = secondaryName,
                        onValueChange = { secondaryName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Display name (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, secondaryName)
                        name = ""
                        secondaryName = ""
                        showAddFriend = false
                    }
                }) { Text("Add person") }
            },
            dismissButton = {
                TextButton(onClick = { showAddFriend = false; name = ""; secondaryName = "" }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DailyGroupHeader(title: String) {
    Text(
        title,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
        style = M3Type.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun HomeFriendItem(row: FriendRow, onQuick: (Long) -> Unit, onOpen: (Long) -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val semantic = biteColors()
    val muted = scheme.onSurfaceVariant
    val primaryName = displayName(row.friend.secondaryName?.takeIf { it.isNotBlank() } ?: row.friend.name)
    val originalName = displayName(row.friend.name)
    val owing = row.owed > 0
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        onClick = { onOpen(row.friend.id) }
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialsAvatar(primaryName, size = 40.dp, containerColor = semantic.avatarContainer, contentColor = semantic.avatarText)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(primaryName, style = M3Type.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface, maxLines = 1)
                if (!originalName.equals(primaryName, ignoreCase = true)) {
                    Text(originalName, style = M3Type.bodySmall, color = muted, maxLines = 1)
                }
                if (!originalName.equals("Myself", ignoreCase = true)) {
                    Text(
                        if (row.owed < 0) "${statusText(row.owed)} · ${row.advanceDays} ${if (row.advanceDays == 1) "day" else "days"} remaining" else statusText(row.owed),
                        style = M3Type.bodyMedium.copy(fontWeight = if (owing) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (owing) semantic.owedAccent else muted
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            if (row.foodToday) {
                Surface(
                    onClick = { onQuick(row.friend.id) },
                    modifier = Modifier.height(32.dp),
                    shape = CircleShape,
                    color = scheme.surfaceVariant,
                    contentColor = muted
                ) {
                    Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Outlined.EventAvailable, contentDescription = "Undo today's food", modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Added today", style = M3Type.labelMedium, color = muted)
                    }
                }
            } else {
                FilledTonalButton(
                    onClick = { onQuick(row.friend.id) },
                    modifier = Modifier.height(32.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = semantic.buttonTonalContainer, contentColor = semantic.buttonTonalContent)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add", style = M3Type.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun EmptyFriendsState(hasFriends: Boolean, searching: Boolean = false) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            when {
                searching -> "No people found"
                hasFriends -> "Nothing in this filter"
                else -> "Start your BiteLedger"
            },
            style = M3Type.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                searching -> "Try a different name or clear your search."
                hasFriends -> "Try another filter to see your people."
                else -> "Tap Add person to start tracking shared food expenses."
            },
            style = M3Type.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
