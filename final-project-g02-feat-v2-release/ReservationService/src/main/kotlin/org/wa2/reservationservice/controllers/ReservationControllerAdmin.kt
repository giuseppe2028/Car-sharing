package org.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.Page
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import org.wa2.reservationservice.dtos.AnalyticsDTOs.AnalyticsDTO
import org.wa2.reservationservice.dtos.AnalyticsDTOs.VehicleAnalyticsDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.GetCurrentReservationsDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.GetPastReservationsDTO
import org.wa2.reservationservice.services.ReservationService
import org.wa2.reservationservice.utils.ReservationSortField
import java.util.*

@Tag(name = "/reservations", description = "This manage all the resources related to the reservations")
@RestController
@RequestMapping("/api/v1/reservations")
class ReservationControllerAdmin(
    private val reservationService: ReservationService
) {

    @Operation( summary = "Retrieve all current reservations for an Admin")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/current")
    fun getCurrentReservationsAdmin(
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") startDate: Date?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") endDate: Date?,
        @RequestParam(required = false) pickupAddress: String?,
        @RequestParam(required = false) pickoffAddress: String?,
        @RequestParam(required = false) username: String?,
        @RequestParam(required = false) carModel: String?,
        @RequestParam("sort", required = false) sort: ReservationSortField?,
        @RequestParam("order", required = false, defaultValue = "asc") order: String?,
    ): Page<GetCurrentReservationsDTO> {
        return reservationService.getCurrentReservationsAdmin(limit, page,username,carModel,startDate,endDate,pickupAddress,pickoffAddress,sort,order)
    }

    @Operation( summary = "Retrieve all past reservations for an Admin")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/past")
    fun getPastReservationsAdmin(
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") startDate: Date?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") endDate: Date?,
        @RequestParam(required = false) pickupAddress: String?,
        @RequestParam(required = false) pickoffAddress: String?,
        @RequestParam(required = false) username: String?,
        @RequestParam(required = false) carModel: String?,
        @RequestParam("sort", required = false) sort: ReservationSortField?,
        @RequestParam("order", required = false, defaultValue = "asc") order: String?,
    ): Page<GetPastReservationsDTO> {
        return reservationService.getPastReservationsAdmin(limit, page,username,carModel,startDate,endDate,pickupAddress,pickoffAddress,sort,order)
    }

    @Operation( summary = "Retrieve analytics for past reservations")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/analytics")
    fun getAnalytics(): AnalyticsDTO {
        return reservationService.getAnalytics()
    }

    @Operation( summary = "Retrieve analytics for specific vehicle")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/analytics/{vehicleId}")
    fun getVehicleAnalytics(@PathVariable vehicleId: Long): VehicleAnalyticsDTO {
        return reservationService.getVehicleAnalytics(vehicleId)
    }

}