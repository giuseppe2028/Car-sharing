package org.wa2.reservationservice.networkData

import java.math.BigDecimal

data class CreateOrderBody (
    val reservationId: Long,
    val amount: Double,
    val userId: Long,
    val billingAddress: String,
    val zipCode: String,
    val country: String,
)