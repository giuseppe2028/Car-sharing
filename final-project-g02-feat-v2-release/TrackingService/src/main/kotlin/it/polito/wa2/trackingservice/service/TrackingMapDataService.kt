package it.polito.wa2.trackingservice.service

import it.polito.wa2.trackingservice.dtos.TrackingMapDataDTO
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface TrackingMapDataService {
    fun insertFrequentedArea()
    fun getFrequentedAreas(month: Int, year:Int):List<TrackingMapDataDTO>
}