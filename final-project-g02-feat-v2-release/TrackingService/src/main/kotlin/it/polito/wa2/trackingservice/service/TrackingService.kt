package it.polito.wa2.trackingservice.service

import it.polito.wa2.trackingservice.dtos.TrackingDataDTO
import it.polito.wa2.trackingservice.entities.TrackingData
import jakarta.validation.Valid
import java.time.LocalDateTime

interface TrackingService {
    fun insertTrackingData(@Valid trackingDataDTO: TrackingDataDTO): TrackingData
    fun getAllTrackingData(carId:String,from:LocalDateTime,to:LocalDateTime):List<TrackingDataDTO>?
}