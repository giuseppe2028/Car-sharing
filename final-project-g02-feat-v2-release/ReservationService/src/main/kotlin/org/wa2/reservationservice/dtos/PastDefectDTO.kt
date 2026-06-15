package org.wa2.reservationservice.dtos

import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.wa2.reservationservice.entities.PastDefect
import org.wa2.reservationservice.entities.Vehicle
import java.util.*

data class PastDefectDTO(
    val id: Long,

    @field:NotNull(message = "Defect date is required")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    val defectDate: Date,

    @field:NotBlank(message = "Description cannot be blank")
    val description: String
)

fun PastDefect.toDTO() = PastDefectDTO(
    id = this.id,
    defectDate = this.defectDate,
    description = this.description
)

fun PastDefectDTO.toEntity(vehicle: Vehicle) = PastDefect(
    id = this.id,
    defectDate = this.defectDate,
    description = this.description,
    vehicle = vehicle
)
