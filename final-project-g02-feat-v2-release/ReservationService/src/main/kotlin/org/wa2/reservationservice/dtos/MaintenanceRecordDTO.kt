package org.wa2.reservationservice.dtos

import jakarta.persistence.Enumerated
import jakarta.validation.constraints.FutureOrPresent
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import org.springframework.validation.annotation.Validated
import java.util.Date
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.utils.MaintenanceUtils
import org.wa2.reservationservice.validators.EnumValidator

@Validated
data class MaintenanceRecordDTO(
    val id: Long,

    @field:NotBlank(message = "Description cannot be blank")
    val description: String,

    @field:NotNull(message = "Status is required")
    @field:EnumValidator(enumClass = Status::class, message = "Invalid status type")
    val status: Status,


    @field:FutureOrPresent(message = "scheduledMaintenanceDate cannot be past")
    @field:NotNull(message = "Scheduled maintenance date is required")
    val scheduledMaintenanceDate: Date,


    @field:PastOrPresent(message = "requestMaintenanceDate cannot be future")
    @field:NotNull(message = "Request maintenance date cannot be null")
    val requestMaintenanceDate: Date,

    @field:FutureOrPresent(message = "ReservationDate cannot be past")
    @field:NotNull(message = "End maintenance date cannot be null")
    val endMaintenanceDate: Date,
)

fun MaintenanceRecord.toDTO() = MaintenanceRecordDTO(
    id = this.id,
    description = this.description,
    scheduledMaintenanceDate = this.scheduledMaintenanceDate,
    requestMaintenanceDate = this.requestMaintenanceDate,
    endMaintenanceDate = this.endMaintenanceDate,
    status = MaintenanceUtils.calculateStatus(this)
)

fun MaintenanceRecordDTO.toEntity(): MaintenanceRecord {
    return MaintenanceRecord(
        id = this.id,
        description = this.description,
        scheduledMaintenanceDate = this.scheduledMaintenanceDate,
        requestMaintenanceDate = this.requestMaintenanceDate,
        endMaintenanceDate = this.endMaintenanceDate,
    )
}