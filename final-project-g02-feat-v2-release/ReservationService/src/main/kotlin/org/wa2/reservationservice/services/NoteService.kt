package org.wa2.reservationservice.services

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.wa2.reservationservice.dtos.GetAllNotesDTO
import org.wa2.reservationservice.dtos.InsertNoteDTO
import org.wa2.reservationservice.dtos.ModifyNoteDTO
import org.wa2.reservationservice.dtos.VehicleNoteDTO
import org.wa2.reservationservice.enums.VehicleNotesSortField
import java.util.*

interface NoteService {
    fun getAllNotes(limit:Int, page:Int, startingDate: Date?, endingDate: Date?, author:String?, vehicleId:Long, sort: VehicleNotesSortField?, order:String?): Page<GetAllNotesDTO>
    fun getNote(noteId:Long,vehicleId: Long):GetAllNotesDTO
    fun insertNote(@Valid note:InsertNoteDTO,vehicleId:Long): VehicleNoteDTO
    fun modifyNote(@Valid note:ModifyNoteDTO,vehicleId: Long,noteId: Long):VehicleNoteDTO
    fun deleteNote(noteId:Long,vehicleId: Long)
}