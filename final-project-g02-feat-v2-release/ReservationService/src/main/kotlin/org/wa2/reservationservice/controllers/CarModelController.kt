package org.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import org.wa2.reservationservice.dtos.AllCarModelDTO
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.enums.CarModelSortField
import org.wa2.reservationservice.services.CarModelService


@Tag(name = "/car-model", description = "This is the Car Model Controller")
@RestController
@RequestMapping("/api/v1")
class CarModelController(private val carModelService: CarModelService) {
    private val logger = LoggerFactory.getLogger(CarModelController::class.java)
    @Operation( summary = "Retrieve a list of all car models available in the catalogue.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/models")
    fun getCarModels(
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam("sort", required = false) sort: CarModelSortField?,
        @RequestParam("order", required = false, defaultValue = "asc") order: String?,
        @AuthenticationPrincipal jwt: Jwt?,
        @RequestParam(required = false) model:String?,
        @RequestParam(required = false) year: Int?,
        @RequestParam(required = false) brand:String?,
        @RequestParam(required = false) engineType:String?,
        @RequestParam(required = false) segment:String?,
        @RequestParam(required = false) seating_capacity:Int?,
        @RequestParam(required = false) starting_price:Double?,
        @RequestParam(required = false) end_price:Double?,
        @RequestParam(required = false) trasmission:String?,
        @RequestParam(required = false) startAvailabilityDate: String?,
        @RequestParam(required = false) endAvailabilityDate: String?
    ): Page<AllCarModelDTO> {
        val username = jwt?.getClaim<String>("preferred_username")
        val a = carModelService.getAllCarModels(limit,page,model,year,brand,engineType,segment,seating_capacity,starting_price,end_price,trasmission,sort,order,startAvailabilityDate,endAvailabilityDate,username)
        return a;
    }


    @Operation(summary = "Retrieve a specific car model")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not Found - Car model does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
    @GetMapping("/models/{carModelId}")
    fun getSpecificCarModel(@PathVariable carModelId: Long): CarModelDTO {
        return carModelService.getCarModel(carModelId)
    }

    @Operation( summary = "Create a new car model")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "400", description = "Bad request - Request body not formated properly"),
        ApiResponse(responseCode = "409", description = "Conflict - Car model already exists"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/models/")
    fun postSpecificCarModel(@RequestBody carModel: CarModelDTO):CarModelDTO {
        return carModelService.insertCarModel(carModel)
    }

    @Operation( summary = "Modify car model")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not found - Car model does not exist"),
        ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @PutMapping("/models/{carModelId}")
    fun putSpecificCarModel(
        @PathVariable carModelId:Long,
        @RequestBody carModelDTO: CarModelDTO
    ):CarModelDTO{
        return carModelService.modifyCarModel(carModelId,carModelDTO)
    }

    @Operation( summary = "Delete a car model")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not Found - Car model does not exist"),
        ApiResponse(responseCode = "401", description = "Unauthorized"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
    ])
    @DeleteMapping("/models/{carModelId}")
    fun deleteSpecificCarModel(@PathVariable carModelId:Long){
        carModelService.deleteCarModel(carModelId)
    }

}