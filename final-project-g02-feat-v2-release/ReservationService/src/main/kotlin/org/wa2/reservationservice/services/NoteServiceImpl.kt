package org.wa2.reservationservice.services

import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.data.crossstore.ChangeSetPersister
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.entities.VehicleNote
import org.wa2.reservationservice.enums.VehicleNotesSortField
import org.wa2.reservationservice.enums.VehicleSortField
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.utils.CarModelSpecification
import org.wa2.reservationservice.utils.NoteSpecification
import org.wa2.reservationservice.utils.VehicleSpecification
import java.util.*
import kotlin.math.log

@Service
@Validated
class NoteServiceImpl(private val noteRepository: NoteRepository, private val vehicleRepository: VehicleRepository):NoteService {

    private val logger = LoggerFactory.getLogger(NoteServiceImpl::class.java)

    override fun getAllNotes(limit: Int, page: Int, startingDate:Date?, endingDate: Date?, author:String?, vehicleId:Long, sort: VehicleNotesSortField?, order:String?): Page<GetAllNotesDTO> {

        if(!vehicleRepository.existsVehicleById(vehicleId)) throw VehicleNotFoundException("Vehicle is not found")
        if(limit <= 0 || page < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")
        logger.info(sort?.field)
        val sortPageable = if (sort == null) {
            Sort.unsorted()
        } else {
            when (order?.lowercase()) {
                "asc" -> Sort.by(Sort.Direction.ASC, sort.field)
                "desc" -> Sort.by(Sort.Direction.DESC, sort.field)
                else -> throw SortNotValidException("order must be 'asc' or 'desc' when sort is provided")
            }
        }


        val pageable = PageRequest.of(page, limit,sortPageable)

        var spec: Specification<VehicleNote?>? = NoteSpecification.hasVehicleId(vehicleId)

        if(author != null) {
            spec = Specification.where(NoteSpecification.hasAuthor(author))
        }
        if(startingDate != null || endingDate != null) {
            spec = spec?.and(NoteSpecification.dataRange(startingDate,endingDate))
        }

        return noteRepository.findAll(spec ?: Specification.where(null), pageable).map { it.toDto() }
    }

    override fun getNote(noteId: Long,vehicleId: Long): GetAllNotesDTO {

        if(!vehicleRepository.existsVehicleById(vehicleId)) throw VehicleNotFoundException("Vehicle is not found")

        return noteRepository.findVehicleNoteByIdAndVehicleId(noteId,vehicleId)?.toDto() ?: throw NoteNotFoundException("Error: Vehicle note not found")
    }

    override fun insertNote(note: InsertNoteDTO,vehicleId:Long): VehicleNoteDTO {
        logger.info("vehicle_ID: $vehicleId, note_vehicle_id: ${note}")
        if(vehicleId != note.vehicleId) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "ID mismatch between path and body")

        val vehicle = vehicleRepository.findVehicleById(note.vehicleId) ?: throw VehicleNotFoundException("Error: Vehicle not found")

        val result = noteRepository.save(note.copy().toEntity(vehicle)).toDTO()
        logger.info("Insert new note with values: $result")

        return result
    }

    override fun modifyNote(note: ModifyNoteDTO,vehicleId: Long,noteId: Long): VehicleNoteDTO {
        logger.info("vehicle_ID: $vehicleId, note_vehicle_id: ${note.id} ${noteId}")

        if(noteId != note.id) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Note ID mismatch between path and body")
        if(!noteRepository.existsVehicleNotesById(note.id)) throw NoteNotFoundException("Error: Vehicle note not found")

        val vehicle = vehicleRepository.findVehicleById(vehicleId) ?: throw VehicleNotFoundException("Error: Vehicle not found")

        val result = noteRepository.save(note.toEntity(vehicle)).toDTO()
        logger.info("Modify note with values: $result")

        return result

    }

    @Transactional
    override fun deleteNote(noteId: Long, vehicleId: Long) {
        if(!vehicleRepository.existsById(vehicleId)) throw VehicleNotFoundException("Error: Vehicle not found")
        if(!noteRepository.existsVehicleNotesById(noteId)) throw NoteNotFoundException("Error: Vehicle note not found")
        noteRepository.deleteVehicleNoteById(noteId)
        logger.info("The note with id $noteId was deleted")
    }
}