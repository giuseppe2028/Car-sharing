package it.polito.wa2.trackingservice.service

import it.polito.wa2.trackingservice.dtos.TrackingDataDTO
import it.polito.wa2.trackingservice.dtos.toDTO
import it.polito.wa2.trackingservice.dtos.toEntity
import it.polito.wa2.trackingservice.entities.TrackingData
import it.polito.wa2.trackingservice.repositories.TrackingServiceRepository
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

@Service
@Validated
class TrackingServiceImp(
    private val trackingServiceRepository: TrackingServiceRepository
):TrackingService {

    override fun insertTrackingData(trackingDataDTO: TrackingDataDTO): TrackingData {
        val lastTrackingData = trackingServiceRepository.findFirstByCarIdOrderByIdDesc(trackingDataDTO.carId)
        if(lastTrackingData == null || trackingDataDTO.latitude != lastTrackingData.latitude && trackingDataDTO.longitude != lastTrackingData.longitude ) {
            //update the position
           return trackingServiceRepository.save(trackingDataDTO.toEntity())
        }
        return lastTrackingData
    }

    override fun getAllTrackingData(carId: String, from: LocalDateTime,to:LocalDateTime): List<TrackingDataDTO>? {
        return trackingServiceRepository.findAllByCarIdAndTrackingRegistrationTimeBetween(carId,from,to)?.map{it.toDTO()}
    }

}