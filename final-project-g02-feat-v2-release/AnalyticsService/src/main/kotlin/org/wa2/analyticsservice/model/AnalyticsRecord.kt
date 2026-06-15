package org.wa2.analyticsservice.model

import org.wa2.analyticsservice.events.ReservationEvent
import org.wa2.analyticsservice.streams.CityCount
import java.time.Instant

data class AnalyticsRecord(
    val type: String,           // tipo di metrica (es. MAX_ROUTE, AVG_DURATION, BEST_EVAL)
    val payload: Any?,          // valore generico (può essere CityCount, Double, ReservationEvent, ecc.)
    val timestamp: Long = Instant.now().toEpochMilli()  // quando è stato prodotto
)

data class GlobalAnalytics(
    val maxPickupCity: CityCount? = null,
    val maxDropoffCity: CityCount? = null,
    val maxRoute: CityCount? = null,
    val avgDuration: Double? = null,
    val bestEval: ReservationEvent? = null,
    val worstEval: ReservationEvent? = null,
    val reservationCountsByStatus: Map<String, Long>? = null,
    val maintenanceCountsByStatus: Map<String, Long>? = null
)
