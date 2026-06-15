package org.wa2.reservationservice.controllers


import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.wa2.reservationservice.dtos.MaintenanceRecordDTO
import org.wa2.reservationservice.enums.CarModelSortField
import org.wa2.reservationservice.enums.MaintenanceSortField
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.services.MaintenanceService
import java.util.*

@RestController
@RequestMapping("/api/v1/vehicles")
class MaintenanceController(
    private val maintenanceService: MaintenanceService
) {
    @Operation(summary = "Retrieve all maintenance records for a specific vehicle")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK",),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
            ApiResponse(responseCode = "404", description = "Not - Limit and page must be greater than zero"),
        ]
    )
    @GetMapping("/{vehicleId}/maintenances")
    fun getMaintenances(
        @PathVariable vehicleId: Long,
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam("sort", required = false) sort: MaintenanceSortField?,
        @RequestParam("order", required = false, defaultValue = "asc") order: String?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") scheduledMaintenanceDate: Date?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") startingDate: Date?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") endingDate: Date?,
        @RequestParam(required = false) status: Status?,
    ): Page<MaintenanceRecordDTO> {
         return maintenanceService.getAllMaintenancesFromVehicle(limit,page, vehicleId,scheduledMaintenanceDate,status,startingDate,endingDate,sort,order)
    }

    @Operation(summary = "Insert a maintenance")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Create new maintenance"),
            ApiResponse(responseCode = "409", description = "Conflict: The maintenance already exists"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),

        ]
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/{vehicleId}/maintenances")
    fun postMaintenanceOfSpecificVehicle(
        @PathVariable vehicleId: Long,
        @RequestBody maintenanceRecord: MaintenanceRecordDTO
    ): MaintenanceRecordDTO {
        return maintenanceService.insertMaintenanceRecord(maintenanceRecord, vehicleId)
    }

    @Operation(summary = "retrieve a specific maintenance")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Create"),
            ApiResponse(responseCode = "404", description = "Not Found - Maintenance does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @GetMapping("/{vehicleId}/maintenances/{maintenanceId}")
    fun getMaintenanceOfSpecificVehicle(@PathVariable vehicleId: Long, @PathVariable maintenanceId: Long): MaintenanceRecordDTO {
        return maintenanceService.getMaintenanceFromVehicleById(vehicleId, maintenanceId)
    }

    @Operation(summary = "modify a specific maintenance")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not Found - Maintenance does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PutMapping("/{vehicleId}/maintenances/{maintenanceId}")
    fun putMaintenanceOfSpecificVehicle(@PathVariable vehicleId: Long, @PathVariable maintenanceId: Long, @RequestBody maintenanceRecord: MaintenanceRecordDTO): MaintenanceRecordDTO {
        return maintenanceService.modifyMaintenanceRecord(vehicleId, maintenanceId, maintenanceRecord)
    }


    @Operation( summary = "Delete a maintenance record")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not Found - Maintenance record does not exist"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @DeleteMapping("/{vehicleId}/maintenances/{maintenanceId}")
    fun deleteMaintenanceRecordOfSpecificVehicle(@PathVariable vehicleId: Long, @PathVariable maintenanceId: Long){
        maintenanceService.deleteMaintenanceRecord(vehicleId, maintenanceId)
    }
}