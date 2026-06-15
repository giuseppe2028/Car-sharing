package org.wa2.reservationservice.data

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class PayPalOutboxEventData(
    val id:Long,
    val paypalToken: String,
    val payerId: String,
    val reservationId:Long,
    val status: String,
)