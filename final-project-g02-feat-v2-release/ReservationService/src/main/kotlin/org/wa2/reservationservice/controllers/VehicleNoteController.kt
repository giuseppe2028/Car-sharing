package org.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.data.domain.Page
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.entities.VehicleNote
import org.wa2.reservationservice.enums.VehicleNotesSortField
import org.wa2.reservationservice.enums.VehicleSortField
import org.wa2.reservationservice.services.NoteService
import org.wa2.reservationservice.services.NoteServiceImpl
import java.util.*

@RestController
@RequestMapping("/api/v1")
class VehicleNoteController(
    private val noteService:NoteService
) {

    @Operation(summary = "get all notes of a specific vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @GetMapping("/vehicles/{vehicleId}/notes")
    fun getNotesOfSpecificVehicle(
        @PathVariable vehicleId: Long,
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam("sort") sort: VehicleNotesSortField?,
        @RequestParam("order") order: String?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") startingDate: Date?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") endingDate: Date?,
        @RequestParam(required = false) author:String?,
    ): Page<GetAllNotesDTO> {
        return noteService.getAllNotes(limit,page,startingDate,endingDate,author,vehicleId,sort,order)
    }

    @Operation(summary = "insert a note of a specific vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PostMapping("/vehicles/{vehicleId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    fun postNotesOfSpecificVehicle(@PathVariable vehicleId:Long, @RequestBody note:InsertNoteDTO): VehicleNoteDTO {
        return noteService.insertNote(note,vehicleId)
    }

    @Operation(summary = "get a note of a specific vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "404", description = "Not Found - Note does not exist"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @GetMapping("/vehicles/{vehicleId}/notes/{noteId}")
    fun getNoteOfSpecificVehicle(@PathVariable vehicleId:Long, @PathVariable noteId: Long):GetAllNotesDTO{
        return noteService.getNote(noteId,vehicleId)
    }

    @Operation(summary = "modify a note of a specific vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "404", description = "Not Found - Note does not exist"),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PutMapping("/vehicles/{vehicleId}/notes/{noteId}")
    fun modifyNoteOfSpecificVehicle(
        @PathVariable vehicleId:Long,
        @PathVariable noteId: Long,
        @RequestBody note:ModifyNoteDTO
    )
    :VehicleNoteDTO{
        return noteService.modifyNote(note,vehicleId,noteId)
    }

    @Operation(summary = "delete a note of a specific vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "404", description = "Not Found - Note does not exist"),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @DeleteMapping("/vehicles/{vehicleId}/notes/{noteId}")
    fun deleteNoteOfSpecificVehicle(@PathVariable vehicleId:Long, @PathVariable noteId: Long){
        noteService.deleteNote(noteId,vehicleId)
    }


}