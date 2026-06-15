package org.wa2.paymentservice.dtos

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import org.wa2.paymentservice.entities.PaymentOrder
import org.wa2.paymentservice.enums.Currency
import org.wa2.paymentservice.enums.PaymentStatus
import java.math.BigDecimal
import java.time.LocalDateTime

@Validated
data class PaymentOrderDTO(
    val id: Long? = null,

    @field:NotNull(message = "Reservation cannot be null")
    val reservationId: Long,

    @field:NotNull(message = "Total amount cannot be null")
    @field:Min(value = 0, message = "Total amount cannot be negative")
    val amount: Double,

    @field:NotNull
    val currency: Currency,

    @field:NotNull
    val status: String,

    val paypalOrderId: String? = null,

    val paypalPaymentId: String? = null,

    @field:NotNull
    val createdAt: LocalDateTime,

    val completedAt: LocalDateTime? = null,

    val billingDetailsId: Long? = null,
)

fun PaymentOrder.toDTO(): PaymentOrderDTO = PaymentOrderDTO(
    id = this.id,
    reservationId = this.reservationId,
    amount = this.amount,
    currency = this.currency,
    paypalOrderId = this.paypalOrderId,
    createdAt = this.createdAt ?: LocalDateTime.now(),
    status = this.status,
    //billingDetailsId = this.billingDetails?.id ?: 0
)