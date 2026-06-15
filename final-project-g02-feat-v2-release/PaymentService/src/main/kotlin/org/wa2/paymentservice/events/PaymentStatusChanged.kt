package org.wa2.paymentservice.events

data class PaymentStatusChanged(
    val paymentId: Long,
    val reservationId: Long,
    val status: String,
    val amount: Double,
    val currency: String,
    val eventAt: Long
)
