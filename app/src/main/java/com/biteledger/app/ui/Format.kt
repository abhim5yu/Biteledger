package com.biteledger.app.ui

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun money(amount: Int): String =
    "₹" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")).format(amount)

fun dateText(ts: Long): String =
    Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate()
        .format(DateTimeFormatter.ofPattern("d MMM yyyy"))

fun statusText(owed: Int): String = when {
    owed > 0 -> "Owes you ${money(owed)}"
    owed < 0 -> "Advance ${money(-owed)}"
    else -> "Settled"
}

/** "adharsh kumar" -> "Adharsh Kumar" */
fun displayName(raw: String): String =
    raw.trim().split(Regex("\\s+")).joinToString(" ") { w ->
        w.replaceFirstChar { it.uppercase() }
    }
