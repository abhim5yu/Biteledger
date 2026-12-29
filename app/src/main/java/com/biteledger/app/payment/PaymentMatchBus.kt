package com.biteledger.app.payment

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal

data class MatchedPayment(
    val id: String,
    val payer: String,
    val amount: BigDecimal,
    val receivedAt: Long
)

object PaymentMatchBus {
    private val _matches = MutableStateFlow<List<MatchedPayment>>(emptyList())
    val matches: StateFlow<List<MatchedPayment>> = _matches.asStateFlow()

    @Synchronized
    fun publish(payment: MatchedPayment) {
        _matches.value = (listOf(payment) + _matches.value.filterNot { it.id == payment.id }).take(20)
    }
}
