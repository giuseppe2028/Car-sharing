package org.wa2.reservationservice.dtos.ReservationDTOs

import jakarta.validation.Valid
import jakarta.validation.constraints.*
import org.wa2.reservationservice.dtos.CreateMaintenanceRequest
import java.util.*

data class ModifyCurrentReservationDTO(
    @field:Min(1, message = "Vehicle evaluation must be at least 1")
    @field:Max(10, message = "Vehicle evaluation must be at most 10")
    val vehicleEvaluation: Int,

    @field:NotBlank(message = "Vehicle evaluation description is required")
    val vehicleEvaluationDescription: String,

    @field:PositiveOrZero(message = "Kilometers driven cannot be negative")
    val kilometersDriven: Double,

    @field:Min(1, message = "Cleanliness score must be at least 1")
    @field:Max(10, message = "Cleanliness score must be at most 10")
    val cleanlinessScore: Int,

    val cleanlinessNotes: String?,

    val damageAssessment: String?,

    val hasDamage: Boolean,

    @field:PastOrPresent(message = "Actual return date cannot be in the future")
    @field:NotNull(message = "Actual return date is required")
    val actualReturnDate: Date,

    @field:Size(max = 1000, message = "Staff notes cannot exceed 1000 characters")
    val staffNotes: String?,

    @field:Valid
    val maintenanceRecords: List<CreateMaintenanceRequest> = emptyList()
)