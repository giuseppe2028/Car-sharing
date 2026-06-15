package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import java.util.*

data class ModifyNoteDTO(
    @field:NotNull(message = "id cannot be null")
    var id:Long,
    @field:NotBlank(message = "Note description cannot be blank")
    val note:String,

    @field:NotNull(message = "ReservationDate cannot be null")
    val noteDate: Date,

    @field:NotBlank(message = "Author name cannot be blank")
    val author:String,

    @field:NotNull
    val vehicleId:Long,
)

fun ModifyNoteDTO.toEntity(vehicle:Vehicle) = VehicleNote(
    id = this.id,
    vehicle = vehicle,
    note = note,
    author = this.author,
    noteDate = this.noteDate
)