package org.wa2.analyticsservice.dtos

import org.wa2.analyticsservice.events.ReservationEvent
import org.wa2.analyticsservice.streams.CityCount

data class GeneralAnalyticsDTO(
    val maxPickupCity: CityCount? = null,
    val maxDropoffCity: CityCount? = null,
    val maxRoute: CityCount? = null,
    val avgDuration: Double? = null,
    val bestEval: ReservationEvent? = null,
    val worstEval: ReservationEvent? = null,
    val reservationCountsByStatus: Map<String, Long>? = null,
    val maintenanceCountsByStatus: Map<String, Long>? = null
)



