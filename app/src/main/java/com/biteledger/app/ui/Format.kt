package com.biteledger.app.ui

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun money(amount: Int): String =
    "₹" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")).format(amount)

fun dateText(ts: Long): String =
    Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate()
        .format(DateTimeFormatter.ofPattern("d MMM yyyy"))

fun relativeDateText(ts: Long): String {
    val date = Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate()
    return when (date) {
        LocalDate.now() -> "Today"
        LocalDate.now().minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
    }
}

fun statusText(owed: Int): String = when {
    owed > 0 -> "Owes ${money(owed)}"
    owed < 0 -> "Advance ${money(-owed)}"
    else -> "₹0 · All settled"
}

/** "adharsh kumar" -> "Adharsh Kumar" */
fun displayName(raw: String): String =
    raw.trim().split(Regex("\\s+")).joinToString(" ") { w ->
        w.replaceFirstChar { it.uppercase() }
    }

/**
 * Orders Home groups with the most recent add pinned first and the most recent undo
 * pinned last. All remaining people are alphabetically ordered by their visible name.
 */
fun orderDailyGroups(rows: List<FriendRow>): Pair<List<FriendRow>, List<FriendRow>> {
    fun sortName(row: FriendRow): String =
        row.friend.secondaryName?.takeIf { it.isNotBlank() } ?: row.friend.name

    val today = LocalDate.now(ZoneId.systemDefault())
    fun actionWasToday(row: FriendRow): Boolean =
        row.friend.lastDailyActionAt > 0 &&
            Instant.ofEpochMilli(row.friend.lastDailyActionAt).atZone(ZoneId.systemDefault()).toLocalDate() == today

    val added = rows.filter { it.foodToday }
    val notAdded = rows.filterNot { it.foodToday }
    val latestAdded = added
        .filter { it.friend.lastDailyActionAdded && actionWasToday(it) }
        .maxByOrNull { it.friend.lastDailyActionAt }
    val latestUndone = notAdded
        .filter { !it.friend.lastDailyActionAdded && actionWasToday(it) }
        .maxByOrNull { it.friend.lastDailyActionAt }

    val addedSorted = added.filterNot { it.friend.id == latestAdded?.friend?.id }
        .sortedBy { sortName(it).lowercase(Locale.ROOT) }
    val notAddedSorted = notAdded.filterNot { it.friend.id == latestUndone?.friend?.id }
        .sortedBy { sortName(it).lowercase(Locale.ROOT) }

    return (listOfNotNull(latestAdded) + addedSorted) to (notAddedSorted + listOfNotNull(latestUndone))
}

/** Number only, e.g. 1,250 (no rupee sign). */
fun amountText(amount: Int): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")).format(kotlin.math.abs(amount))

/** "Adharsh" -> "AD", "Anu Raj" -> "AR" */
fun initials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2)
        else -> "${parts[0][0]}${parts[1][0]}"
    }.uppercase()
}
