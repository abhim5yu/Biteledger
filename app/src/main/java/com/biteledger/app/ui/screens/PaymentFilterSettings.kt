package com.biteledger.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import com.biteledger.app.payment.GPayNotificationListener
import com.biteledger.app.payment.PaymentFilterConfig

@Composable
fun PaymentFilterSettings() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gpay_payment_filter", android.content.Context.MODE_PRIVATE) }
    var names by remember { mutableStateOf(prefs.getString("allowed_payers", "").orEmpty()) }
    var mode by remember { mutableStateOf(prefs.getString("amount_mode", PaymentFilterConfig.MODE_ANY).orEmpty()) }
    var amount by remember { mutableStateOf(prefs.getString("amount_value", "").orEmpty()) }
    var accessEnabled by remember { mutableStateOf(GPayNotificationListener.isNotificationAccessEnabled(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessEnabled = GPayNotificationListener.isNotificationAccessEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Google Pay payment alerts", style = MaterialTheme.typography.titleMedium)
        Text(
            if (accessEnabled) "Notification access is enabled."
            else "Notification access is required to detect incoming payments.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        TextButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            accessEnabled = GPayNotificationListener.isNotificationAccessEnabled(context)
        }) {
            Text(if (accessEnabled) "Open notification access settings" else "Enable notification access")
        }
        OutlinedTextField(
            value = names,
            onValueChange = { names = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Allowed payer names") },
            supportingText = { Text("One name per line. Partial, case-insensitive matches are accepted.") },
            minLines = 2
        )
        Text("Amount filter", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                PaymentFilterConfig.MODE_ANY to "Any",
                PaymentFilterConfig.MODE_EXACT to "Exact",
                PaymentFilterConfig.MODE_MINIMUM to "Minimum"
            ).forEach { (value, label) ->
                Surface(
                    onClick = { mode = value },
                    shape = RoundedCornerShape(50),
                    color = if (mode == value) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        label,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        color = if (mode == value) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        if (mode != PaymentFilterConfig.MODE_ANY) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { char -> char.isDigit() || char == '.' } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Amount in ₹") },
                singleLine = true
            )
        }
        TextButton(onClick = {
            PaymentFilterConfig.save(context, names, mode, amount)
        }) {
            Text("Save payment filters")
        }
    }
}
