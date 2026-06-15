package org.wa2.reservationservice.scheduled

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.wa2.reservationservice.services.ReservationService
import java.text.SimpleDateFormat
import java.util.*


@Component
class ExpiredScheduledReservation(
private val reservationService: ReservationService
) {

    @Scheduled(fixedRate = 120000)
    fun reportCurrentTime() {
        reservationService.moveFromCurrentToPast()
        log.info("Moved From Current To Past")
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(ExpiredScheduledReservation::class.java)

        private val dateFormat = SimpleDateFormat("HH:mm:ss")
    }
}