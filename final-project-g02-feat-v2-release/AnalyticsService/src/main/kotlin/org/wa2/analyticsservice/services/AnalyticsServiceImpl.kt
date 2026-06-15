package org.wa2.analyticsservice.services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.*

@Service
@Validated
class AnalyticsServiceImpl():AnalyticsService {

    private val logger = LoggerFactory.getLogger(AnalyticsServiceImpl::class.java)
    override fun getAnalytics() {
        TODO("Not yet implemented")
    }

    override fun getVehicleAnalytics(vehicleId: Long) {
        TODO("Not yet implemented")
    }

}