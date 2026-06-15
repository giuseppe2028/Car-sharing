package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.NotBlank
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import java.util.*

data class VehicleNoteDTO(
    val id: Long,

    @field:NotNull(message = "Vehicle cannot be null")
    var vehicleId: Long,

    @field:NotNull(message = "Note date is required")
    val noteDate: Date,

    @field:NotBlank(message = "Note cannot be blank")
    val note: String,

    val author: String
)

fun VehicleNote.toDTO(): VehicleNoteDTO = VehicleNoteDTO(
    id = this.id,
    vehicleId = this.vehicle?.id ?: throw IllegalStateException("Vehicle cannot be null"),
    noteDate = this.noteDate,
    note = this.note,
    author = this.author
)
