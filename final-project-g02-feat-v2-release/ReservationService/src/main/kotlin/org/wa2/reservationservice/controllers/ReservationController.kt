package org.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.Page
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import org.wa2.reservationservice.dtos.ReassignVehicleRequest
import org.wa2.reservationservice.dtos.ReassignVehicleResponse
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.services.ReservationService
import org.wa2.reservationservice.utils.ReservationSortField
import java.time.LocalDate
import java.util.*

@Tag(name = "/users/{userId}/reservations", description = "This manage all the resources related to the reservations")
@RestController
@RequestMapping("/api/v1/users/{userId}/reservations")
class ReservationController(
    private val reservationService: ReservationService
) {

    @Operation( summary = "Retrieve all current reservations for a specific user")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/current")
    fun getCurrentReservations(
        @PathVariable userId: Long,
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
    ): Page<GetCurrentReservationsDTO> {
        return reservationService.getCurrentReservations(userId, limit, page)
    }

    @Operation( summary = "Retrieve a specific reservation for a specific user")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "404", description = "Not Found - Reservation does not exist"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/current/{reservationId}")
    fun getCurrentSpecificReservation(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
    ): GetCurrentReservationDTO {
        return reservationService.getSpecificReservation(userId,reservationId)
    }

    @Operation( summary = "Delete a specific reservation for a specific user")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not Found - Reservation does not exist"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @DeleteMapping("/current/{reservationId}")
    fun deleteCurrentReservation(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
    ){
        reservationService.deleteCurrentReservation(userId,reservationId)
    }


    @Operation( summary = "Delete a past reservation for a specific user")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not Found - Reservation does not exist"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @DeleteMapping("/past/{reservationId}")
    fun deletePastReservation(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
    ){
        reservationService.deletePastReservation(userId,reservationId)
    }

    @Operation( summary = "Modify  the reservation. Useful to checkin and checkout reservations")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not found - Reservation does not exist"),
        ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @PatchMapping("/current/{reservationId}/checkout")
    fun patchCurrentSpecificReservation(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
        @RequestBody reservation: ModifyCurrentReservationDTO,
    ):CheckoutResponseDTO{
        return reservationService.patchCurrentSpecificReservation(userId,reservationId,reservation)
    }

    @Operation( summary = "Retrieve a specific past reservation for a specific user")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not found - Past Reservation does not exist"),
        ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])

    @GetMapping("/past/{reservationId}")
    fun getPastSpecificReservation(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
    ): GetPastReservationDTO {
        return reservationService.getPastReservation(reservationId,userId)
    }

    @Operation( summary = "Retrieve all past reservations for a specific user")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/past")
    fun getPastReservations(
        @PathVariable userId: Long,
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") startDate: Date?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") endDate: Date?,
        @RequestParam(required = false) pickupAddress: String?,
        @RequestParam(required = false) pickoffAddress: String?,
        @RequestParam("sort", required = false) sort: ReservationSortField?,
        @RequestParam("order", required = false, defaultValue = "asc") order: String?,

    ):Page<GetPastReservationsDTO> {
        println("FILTRIII:$startDate $endDate $pickupAddress $pickoffAddress ")
        return reservationService.getPastReservations(userId, limit, page,startDate,endDate,pickupAddress,pickoffAddress,sort,order)
    }

    @Operation( summary = "Retrieve all details for a specific reservation")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "400", description = "Bad Request"),
    ])
    @GetMapping("/active/{reservationId}/summary")
    fun getSummaryActiveReservationById(
        @PathVariable reservationId: Long,
    ): SummaryActiveReservationDTO {
        return reservationService.getSummaryActiveReservation(reservationId)
    }

    @GetMapping("/past/{reservationId}/summary")
    fun getSummaryPastReservationById(
        @PathVariable reservationId: Long,
    ): SummaryPastReservationDTO {
        return reservationService.getSummaryPastReservation(reservationId)
    }

    @Operation(summary = "Delete a specific reservation for a specific user by STAFF")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not Found - Reservation does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ]
    )
    @DeleteMapping("/current/{reservationId}/staff")
    fun deleteCurrentReservationByStaff(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
        @RequestBody request: CancelReservationStaffRequest
    ) {
        reservationService.deleteCurrentReservationByStaff(userId, reservationId, request.reason)
    }

    @Operation(summary = "Reassign new Vehicle to the specific reservation")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK - Vehicle reassigned successfully"),
            ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body"),
            ApiResponse(responseCode = "404", description = "Not Found - Reservation or Vehicle does not exist"),
            ApiResponse(responseCode = "409", description = "Conflict - New vehicle is not available for the reservation period"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ]
    )
    @PutMapping("/{reservationId}/reassign")
    fun reassignVehicle(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
        @RequestBody request: ReassignVehicleRequest
    ): ReassignVehicleResponse {
        return reservationService.reassignVehicle(userId, reservationId, request.newVehicleId)
    }

    @Operation( summary = "Confirm pick up of the car by the customer")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not found - Reservation does not exist"),
        ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @PatchMapping("/current/{reservationId}/confirm")
    fun confirmPickUpReservation(
        @PathVariable userId: Long,
        @PathVariable reservationId: Long,
    ) {
        return reservationService.confirmPickup(userId,reservationId)
    }
}