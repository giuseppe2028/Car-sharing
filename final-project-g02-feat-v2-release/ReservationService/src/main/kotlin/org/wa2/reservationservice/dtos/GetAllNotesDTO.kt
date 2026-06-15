package org.wa2.reservationservice.dtos

import org.wa2.reservationservice.entities.VehicleNote
import java.util.*

data class GetAllNotesDTO(
    val id: Long,
    val noteDate: Date,
    val note:String,
    val author:String
)

fun VehicleNote.toDto(): GetAllNotesDTO = GetAllNotesDTO(
    id= this.id,
    noteDate = this.noteDate,
    note = this.note,
    author = this.author
)