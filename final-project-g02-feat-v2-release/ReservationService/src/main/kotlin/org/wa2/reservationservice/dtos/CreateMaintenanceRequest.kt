package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.FutureOrPresent
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import java.util.Date

@Validated
data class CreateMaintenanceRequest(
    @field:NotBlank(message = "Description cannot be blank")
    val description: String,

    @field:FutureOrPresent(message = "scheduledMaintenanceDate cannot be in the past")
    @field:NotNull(message = "Scheduled maintenance date is required")
    val scheduledMaintenanceDate: Date,

    @field:FutureOrPresent(message = "ReservationDate cannot be past")
    @field:NotNull(message = "End maintenance date cannot be null")
    val endMaintenanceDate: Date

)