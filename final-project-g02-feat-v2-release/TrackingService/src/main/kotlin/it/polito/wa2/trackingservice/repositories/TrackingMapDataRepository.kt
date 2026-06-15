package it.polito.wa2.trackingservice.repositories

import it.polito.wa2.trackingservice.entities.TrackingData
import it.polito.wa2.trackingservice.entities.TrackingMapData
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Repository
interface TrackingMapDataRepository: JpaRepository<TrackingMapData, Long> {
    fun findTrackingMapDataByMonthAndYear(@Param("month") month: Int, @Param("year") year: Int): List<TrackingMapData>
}