package it.polito.wa2.trackingservice.repositories

import it.polito.wa2.trackingservice.entities.TrackingData
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface TrackingServiceRepository: JpaRepository<TrackingData, Long> {
    fun findFirstByCarIdOrderByIdDesc(carId: String): TrackingData?
    fun findAllByCarIdAndTrackingRegistrationTimeBetween(carId: String, from: LocalDateTime,to: LocalDateTime):List<TrackingData>?
    fun findAllByTrackingRegistrationTimeBetween(from: LocalDateTime, to: LocalDateTime): List<TrackingData>?

}