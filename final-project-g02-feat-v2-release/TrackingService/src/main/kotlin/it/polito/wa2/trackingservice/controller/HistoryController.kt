package it.polito.wa2.trackingservice.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.trackingservice.dtos.TrackingDataDTO
import it.polito.wa2.trackingservice.dtos.TrackingMapDataDTO
import it.polito.wa2.trackingservice.service.TrackingMapDataService
import it.polito.wa2.trackingservice.service.TrackingService
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date


@Tag(name = "/car-model", description = "This is the Car Model Controller")
@RestController
@RequestMapping("/api/v1/tracking")
class HistoryController(private val trackingService: TrackingService,private val trackingMapDataService: TrackingMapDataService) {

    private val logger = LoggerFactory.getLogger(HistoryController::class.java)

    @Operation( summary = "Retrieve a list of all car models available in the catalogue.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "500", description = "Internal Server Error"),
        ApiResponse(responseCode = "400", description = "Bad Request - Limit and page must be greater than zero"),
    ])
    @GetMapping("/{carId}")
    fun getWayPoints(
        @PathVariable("carId") carId: String,
        @RequestParam(value = "from", required = true) from: LocalDateTime,
        @RequestParam(value = "to", required = true) to: LocalDateTime,

    ):List<TrackingDataDTO>?{
        logger.info("Retrieving tracking data {} {}", from, to)
        return trackingService.getAllTrackingData(carId, from,to)
    }

    @GetMapping("/frequentedArea")
    fun getFrequentedAreas( @RequestParam(value = "month", required = true) month:Int, @RequestParam(value = "year", required = true) year:Int, ):List<TrackingMapDataDTO>?{
        return trackingMapDataService.getFrequentedAreas(month, year)
    }


}