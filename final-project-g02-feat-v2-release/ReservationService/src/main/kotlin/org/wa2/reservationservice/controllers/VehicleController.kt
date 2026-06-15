package org.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.constraints.PositiveOrZero
import org.hibernate.query.Order
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.dtos.ReservationDTOs.CreateReservationDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.GetCurrentReservationDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.InsertedReservationResponseDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.VehicleDatesDTO
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.enums.VehicleSortField
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.services.ReservationService
import org.wa2.reservationservice.services.VehicleOptimizationService
import org.wa2.reservationservice.services.VehicleService
import java.time.LocalDate

@RestController
@RequestMapping("/api/v1")
class VehicleController(
    private val vehicleService: VehicleService,
    private val vehicleOptimizationService: VehicleOptimizationService
) {
    private val logger = java.util.logging.Logger.getLogger(VehicleController::class.java.name)

    @Operation(summary = "Retrieve all vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK",),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
        ]
    )
    @GetMapping("/vehicles")
    fun getVehicles(
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam("sort") sort: VehicleSortField?,
        @RequestParam("order") order: String?,
        @RequestParam(required = false) availability:Availability?,
        @RequestParam(required = false) kilometersTravelled: Double?,
        @RequestParam(required = false) minimumScore: Int?,
        @RequestParam(required = false) carModel: String?,
        @RequestParam(required = false) availableFrom: String?,
        @RequestParam(required = false) availableUntil: String?
    ): Page<AllVehicleDTO> {
        logger.info("getVehicles() with limit: $limit and page: $page")
        return vehicleService.getAllVehicles(limit,page,availability, kilometersTravelled,sort,order, minimumScore, carModel, availableFrom, availableUntil)
    }

    @Operation(summary = "Retrieve a specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK",),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @GetMapping("/vehicles/{vehicleId}")
    fun getSpecificVehicle(@PathVariable vehicleId: Long): VehicleDTO {
        return vehicleService.getVehicle(vehicleId)
    }


    @Operation(summary = "Insert a specific vehicles")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Created"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
            ApiResponse(responseCode = "409", description = "Conflict - Vehicle already exists"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/vehicles")
    fun postSpecificVehicle(@RequestBody vehicleDTO: CreateVehicleDTO): VehicleDTO {
        return vehicleService.insertVehicle(vehicleDTO)
    }

    @Operation(summary = "Modify a specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not found - Vehicle does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PutMapping("/vehicles/{vehicleId}")
    fun putSpecificVehicle(@PathVariable vehicleId: Long, @RequestBody vehicleDTO: ModifyVehicleDTO): VehicleDTO {
        return vehicleService.modifyVehicle(vehicleDTO,vehicleId)
    }


    @Operation(summary = "Delete a specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "403", description = "Forbidden - Vehicle has active reservation"),
            ApiResponse(responseCode = "404", description = "Not found - Vehicle does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @DeleteMapping("/vehicles/{vehicleId}")
    fun deleteSpecificVehicle(@PathVariable vehicleId: Long){
        vehicleService.deleteVehicle(vehicleId)
    }

    @Operation(summary = "Patch/Put a specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PatchMapping("/vehicles/{vehicleId}")
    fun patchSpecificVehicle(@PathVariable vehicleId: Long, @RequestBody vehicleDTO: VehicleDTO): VehicleDTO {
        TODO("to implement")
    }


    @Operation(summary = "Insert a specific reservation")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Created"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
            ApiResponse(responseCode = "403", description = "Your reliability score is too low to rent this vehicle"),
            ApiResponse(responseCode = "404", description = "CarModel not found"),
            ApiResponse(responseCode = "404", description = "user not found"),
            ApiResponse(responseCode = "409", description = "Conflict - Reservation for that vehicle already exists"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/vehicles/{carModelId}/reservations")
    fun insertReservation(
        @RequestBody reservationDTO: CreateReservationDTO,
        @PathVariable carModelId: Long
    ): InsertedReservationResponseDTO {
        return vehicleService.insertReservation(reservationDTO, carModelId)
    }

    @Operation(summary = "GetDates for a specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK",),
            ApiResponse(responseCode = "404", description = "Not Found - Vehicle does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @GetMapping("/vehicles/{vehicleId}/reservations/date")
    fun getDateSpecificVehicle(@PathVariable vehicleId: Long): VehicleDatesDTO {
        return vehicleService.getDatesForVehicle(vehicleId)
    }

    @Operation(summary = "Retrieve all available vehicles for a certain period of time")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK",),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "404", description = "Not Found - Reservation does not exist"),
        ]
    )
    @GetMapping("/vehicles/{reservationId}/available-vehicles")
    fun getAvailableVehicles (@PathVariable reservationId: Long): MutableList<AllVehicleDTO> {
        return vehicleService.getAllAvailableVehicles(reservationId)
    }

    @Operation( summary = "Retrieve unavailable dates for a certain vehicle")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not found - Vehicle does not exist"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @GetMapping("/vehicles/{vehicleId}/unavailable-dates")
    fun getUnavailableDates(
        @PathVariable vehicleId: Long,
    ): List<String> {
        return vehicleService.getUnavailableDates(vehicleId)
    }

    @Operation( summary = "Retrieve unavailable dates for a certain vehicle")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not found - Vehicle does not exist"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @GetMapping("/vehicles/{carModelId}/available-carmodels")
    fun getAvailableVehiclesByCarModel(
        @PathVariable carModelId: Long,
        @RequestParam availableFrom: String,
        @RequestParam availableUntil: String
    ): List<AllVehicleDTO> {
        val startDate = LocalDate.parse(availableFrom)
        val endDate = LocalDate.parse(availableUntil)
        logger.info("DATEE: ${startDate} e ${endDate}" )
        return vehicleService.getAvailableVehiclesByCarModel(carModelId, startDate, endDate)
    }

    @Operation(summary = "Retrieve list od available vehicle ordered by opmtization")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not found - Reservation does not exist"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ]
    )
    @GetMapping("/vehicles/optimized/reassignment/{reservationId}")
    fun getOptimizedVehiclesForReassignment(
        @PathVariable reservationId: Long
    ): List<OptimizedVehicleDTO> {
        return vehicleOptimizationService.getOptimizedVehiclesForReassignment(reservationId)
    }

}