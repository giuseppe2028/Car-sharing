package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import java.util.*

data class InsertNoteDTO(

    @field:NotBlank(message = "Note description cannot be blank")
    val note:String,

    @field:NotNull(message = "ReservationDate cannot be null")
    val noteDate: Date,

    @field:NotBlank(message = "Author name cannot be blank")
    val author:String,

    @field:NotNull
    var vehicleId:Long,
)

fun InsertNoteDTO.toEntity(vehicle:Vehicle) = VehicleNote(
    vehicle = vehicle,
    note = note,
    author = this.author,
    noteDate = this.noteDate,
    id = 0L
)