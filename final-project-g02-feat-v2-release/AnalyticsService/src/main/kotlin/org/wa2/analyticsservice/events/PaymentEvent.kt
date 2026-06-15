package org.wa2.analyticsservice.events

data class PaymentEvent(
    val paymentId: Long,
    val reservationId: Long,
    val status: String,
    val amount: Double,
    val currency: String,
    val eventAt: Long
)
