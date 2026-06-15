package org.wa2.paymentservice.dtos

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import org.wa2.paymentservice.entities.PaymentOrder
import org.wa2.paymentservice.enums.Currency
import java.math.BigDecimal
import java.time.LocalDateTime

@Validated
data class PaymentOrderCreateDTO(

    @field:NotNull(message = "ReservationId cannot be null")
    val reservationId: Long,

    @field:NotNull(message = "Total amount cannot be null")
    @field:Min(value = 0, message = "Total amount cannot be negative")
    val amount: Double,

    @field:NotNull(message = "UserId cannot be null")
    val userId: Long,

    @field:NotNull(message = "Billing address cannot be null")
    @field:NotBlank(message = "Billing address cannot be blank")
    val billingAddress: String,

    @field:NotNull(message = "Zip code cannot be null")
    @field:NotBlank(message = "Zip code cannot be blank")
    val zipCode: String,

    @field:NotNull(message = "Country cannot be null")
    @field:NotBlank(message = "Country cannot be blank")
    val country: String,
)
