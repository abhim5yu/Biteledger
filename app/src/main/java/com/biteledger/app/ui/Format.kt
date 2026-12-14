package com.biteledger.app.ui

import java.text.NumberFormat
import java.time.Instant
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
