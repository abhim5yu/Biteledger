package com.biteledger.app.payment

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.biteledger.app.BuildConfig
import java.math.BigDecimal
import java.util.LinkedHashSet
import java.util.Locale

class GPayNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        if (sbn.packageName != GPAY_PACKAGE) return
        val notification = sbn.notification ?: return
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val body = (
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            )?.toString()?.trim().orEmpty()
        if (title.isBlank() && body.isBlank()) return
        if (BuildConfig.DEBUG) Log.d(TAG, "GPay notification title=[${title}] body=[${body}]")

        val combined = listOf(title, body).filter { it.isNotBlank() }.joinToString(" ")
        if (!RECEIVED_REGEX.containsMatchIn(combined)) return
        val config = PaymentFilterConfig.load(this)
        val payer = config.allowedPayers.firstOrNull { combined.contains(it, ignoreCase = true) } ?: return
        val amount = AMOUNT_REGEX.find(combined)?.groupValues?.getOrNull(1)
            ?.replace(",", "")?.toBigDecimalOrNull() ?: return
        if (!config.accepts(amount)) return

        val normalizedPayer = payer.trim()
        val fingerprint = "${sbn.key}|${amount.stripTrailingZeros().toPlainString()}|${combined.lowercase(Locale.ROOT).trim()}"
        synchronized(seen) {
            if (!seen.add(fingerprint)) return
            if (seen.size > MAX_DEDUPLICATION_ENTRIES) {
                val oldest = seen.first()
                seen.remove(oldest)
            }
        }

        val payment = MatchedPayment(
            id = fingerprint,
            payer = normalizedPayer,
            amount = amount,
            receivedAt = sbn.postTime
        )
        Log.i(TAG, "MATCHED GPay payment: payer=${payment.payer}, amount=₹${payment.amount}")
        PaymentMatchBus.publish(payment)
    }

    companion object {
        const val GPAY_PACKAGE = "com.google.android.apps.nbu.paisa.user"
        private const val TAG = "BiteLedger-GPay"
        private const val MAX_DEDUPLICATION_ENTRIES = 100
        private val seen = LinkedHashSet<String>()

        // Currency is required to avoid interpreting unrelated numbers as payment amounts.
        private val RECEIVED_REGEX = Regex("""(?i)\b(received|credited|paid you|sent you)\b""")
        private val AMOUNT_REGEX = Regex(
            """(?i)(?:₹|rs\.?|inr)\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)"""
        )

        fun isNotificationAccessEnabled(context: Context): Boolean {
            val expected = ComponentName(context, GPayNotificationListener::class.java).flattenToString()
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ).orEmpty()
            return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
        }
    }
}

internal data class PaymentFilterConfig(
    val allowedPayers: List<String>,
    val amountMode: String,
    val amountValue: BigDecimal?
) {
    fun accepts(amount: BigDecimal): Boolean = when (amountMode) {
        MODE_EXACT -> amountValue?.compareTo(amount) == 0
        MODE_MINIMUM -> amountValue != null && amount >= amountValue
        else -> true
    }

    companion object {
        const val MODE_ANY = "ANY"
        const val MODE_EXACT = "EXACT"
        const val MODE_MINIMUM = "MINIMUM"
        private const val PREFS = "gpay_payment_filter"

        fun load(context: Context): PaymentFilterConfig {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val names = prefs.getString("allowed_payers", "").orEmpty()
                .lines().map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase(Locale.ROOT) }
            val mode = prefs.getString("amount_mode", MODE_ANY).orEmpty()
            val amount = prefs.getString("amount_value", "").orEmpty().trim().toBigDecimalOrNull()
            return PaymentFilterConfig(names, mode, amount)
        }

        fun save(context: Context, names: String, mode: String, amount: String) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("allowed_payers", names)
                .putString("amount_mode", mode)
                .putString("amount_value", amount)
                .apply()
        }
    }
}
