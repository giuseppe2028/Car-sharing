package it.polito.wa2.trackingservice.service

import it.polito.wa2.trackingservice.dtos.toDTO
import it.polito.wa2.trackingservice.entities.TrackingMapData
import it.polito.wa2.trackingservice.repositories.TrackingMapDataRepository
import it.polito.wa2.trackingservice.repositories.TrackingServiceRepository
import it.polito.wa2.trackingservice.utils.WayPoint
import it.polito.wa2.trackingservice.utils.computeAreaMap
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.*


@Service
class TrackingMapDataServiceImpl(
    private val trackingMapDataRepository: TrackingMapDataRepository,
    private val trackingServiceRepository: TrackingServiceRepository
):TrackingMapDataService {

    private val logger = LoggerFactory.getLogger(TrackingMapDataServiceImpl::class.java)

    override fun insertFrequentedArea() {
        val startOfPreviousMonth = LocalDate.now()
            .minusMonths(1)
            .withDayOfMonth(1)
            .atStartOfDay()

        val endOfPreviousMonth = LocalDate.now()
            .minusMonths(1)
            .withDayOfMonth(LocalDate.now().minusMonths(1).lengthOfMonth()) // ultimo giorno del mese scorso
            .atTime(LocalTime.MAX)

        val allTrackingDataByMonth =
            trackingServiceRepository
                .findAllByTrackingRegistrationTimeBetween(startOfPreviousMonth, endOfPreviousMonth)
                ?.map {
                    WayPoint(it.trackingRegistrationTime.atZone(ZoneId.systemDefault()).toInstant(),it.latitude,it.longitude)
                }

        logger.info(allTrackingDataByMonth.toString())

        if(allTrackingDataByMonth.isNullOrEmpty()) return
        val areaMap = computeAreaMap(allTrackingDataByMonth,8)
        val entities = areaMap.map { (cellId, areaInfo) ->
            TrackingMapData(
                //-1 because it's previous month
                month = LocalDate.now().monthValue-1,
                year = LocalDate.now().year,
                count = areaInfo.entriesCount,
                idArea = cellId
            )
        }
        trackingMapDataRepository.saveAll(entities)
    }

    override fun getFrequentedAreas(month: Int,year:Int) = trackingMapDataRepository.findTrackingMapDataByMonthAndYear(month,year).map { it.toDTO() }
}
