package org.wa2.paymentservice.dtos

import org.wa2.paymentservice.entities.PaymentOrder

data class PaymentSummaryDTO(
    val amount:Double,
    val paymentStatus:String,
    val billingAddress:String,
    val country:String,
    val zipCode:String,
    val paymentSystem:String,
)
fun PaymentOrder.toPaymentSummaryDTO() = PaymentSummaryDTO(
    amount = this.amount,
    paymentStatus = this.status,
    billingAddress = this.billingAddress ?: "No billing address provided",
    country = this.country ?: "No country provided",
    zipCode = this.zipCode ?: "No zip code provided",
    paymentSystem = this.paymentSystem ?: "No payment system provided",
)