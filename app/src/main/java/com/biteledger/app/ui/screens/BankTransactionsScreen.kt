package com.biteledger.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private data class ImportedTransaction(
    val date: String,
    val description: String,
    val counterparty: String,
    val direction: String,
    val amount: Double
)

@Composable
fun BankTransactionsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var transactions by remember { mutableStateOf<List<ImportedTransaction>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Import a bank statement CSV to search counterparties.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { parseBankCsv(it.readLines()) }
                            ?: emptyList()
                    }.getOrElse { emptyList() }
                }
                transactions = result
                status = if (result.isEmpty()) "No transactions detected. Check that the CSV has a header row and transaction details."
                else "Imported ${result.size} transactions. Data stays on this screen and is not uploaded."
            }
        }
    }

    val matching = remember(transactions, query) {
        if (query.isBlank()) transactions else transactions.filter {
            it.counterparty.contains(query, true) ||
                it.description.contains(query, true)
        }
    }
    val sent = matching.filter { it.direction == "DEBIT" }.sumOf { it.amount }
    val received = matching.filter { it.direction == "CREDIT" }.sumOf { it.amount }
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("Back") }
            Text("Transaction search", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Text("Import a CSV statement, then search by a person's name, UPI ID, or text in the bank narration.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = { picker.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel")) }) {
            Text("Import bank CSV")
        }
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search person, UPI ID or narration") },
            singleLine = true
        )
        if (transactions.isNotEmpty()) {
            Text("Matching transactions: ${matching.size}", fontWeight = FontWeight.SemiBold)
            Text("Sent: ${format.format(sent)}   •   Received: ${format.format(received)}")
            Text("Net sent: ${format.format(sent - received)}", fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(matching) { tx ->
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(tx.counterparty.ifBlank { tx.description }, fontWeight = FontWeight.SemiBold)
                    Text("${tx.date} • ${tx.direction} • ${format.format(tx.amount)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (tx.description.isNotBlank() && tx.description != tx.counterparty) {
                        Text(tx.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun parseBankCsv(lines: List<String>): List<ImportedTransaction> {
    if (lines.size < 2) return emptyList()
    val rows = lines.filter { it.isNotBlank() }.map(::splitCsvLine)
    val header = rows.first().map { it.trim().lowercase(Locale.ROOT) }
    fun column(vararg names: String) = header.indexOfFirst { h -> names.any { h.contains(it) } }
    val dateCol = column("date", "value date", "txn date")
    val narrationCol = column("narration", "description", "particular", "remarks", "details")
    val typeCol = column("type", "dr/cr", "debit/credit", "transaction type")
    val debitCol = column("debit", "withdrawal")
    val creditCol = column("credit", "deposit")
    val amountCol = column("amount", "transaction amount")
    if (narrationCol < 0 || (amountCol < 0 && debitCol < 0 && creditCol < 0)) return emptyList()
    return rows.drop(1).mapNotNull { row ->
        val description = row.getOrNull(narrationCol).orEmpty().trim()
        if (description.isBlank()) return@mapNotNull null
        val debit = row.getOrNull(debitCol)?.cleanAmount()
        val credit = row.getOrNull(creditCol)?.cleanAmount()
        val rawAmount = row.getOrNull(amountCol)?.cleanAmount()
        val typeText = row.getOrNull(typeCol).orEmpty().uppercase(Locale.ROOT)
        val direction = when {
            debit != null && debit > 0 -> "DEBIT"
            credit != null && credit > 0 -> "CREDIT"
            typeText.contains("DEBIT") || typeText == "DR" -> "DEBIT"
            typeText.contains("CREDIT") || typeText == "CR" -> "CREDIT"
            else -> return@mapNotNull null
        }
        val amount = when {
            direction == "DEBIT" && debit != null -> debit
            direction == "CREDIT" && credit != null -> credit
            else -> rawAmount
        } ?: return@mapNotNull null
        if (amount <= 0) return@mapNotNull null
        val counterparty = extractCounterparty(description)
        ImportedTransaction(row.getOrNull(dateCol).orEmpty(), description, counterparty, direction, amount)
    }
}

private fun String.cleanAmount(): Double? =
    replace(",", "").replace("₹", "").replace("INR", "", true).trim()
        .takeIf { it.isNotBlank() && it != "-" }?.toDoubleOrNull()

private fun splitCsvLine(line: String): List<String> {
    val values = mutableListOf<String>()
    val cell = StringBuilder()
    var quoted = false
    var i = 0
    while (i < line.length) {
        val c = line[i]
        if (c == '"') {
            if (quoted && i + 1 < line.length && line[i + 1] == '"') {
                cell.append('"'); i++
            } else quoted = !quoted
        } else if (c == ',' && !quoted) {
            values += cell.toString(); cell.clear()
        } else cell.append(c)
        i++
    }
    values += cell.toString()
    return values
}

private fun extractCounterparty(description: String): String {
    val parts = description.split('/')
    val candidate = parts.lastOrNull { it.contains('@') }
        ?: parts.drop(1).firstOrNull { it.any(Char::isLetter) }
        ?: description
    return candidate.trim().take(80)
}
