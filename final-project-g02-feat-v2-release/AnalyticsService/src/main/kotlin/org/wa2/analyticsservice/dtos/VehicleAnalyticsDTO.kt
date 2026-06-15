package org.wa2.analyticsservice.dtos

import java.util.Date

data class VehicleAnalyticsDTO(
    // Identificazione veicolo
    val vehicleId: Long,
    val licensePlate: String,
    val availability: String,
    val kilometersTravelled: Double,
    val pendingCleaning: Boolean,
    val pendingRepairsFlag: Boolean,
    val minimumScore: Int,

    // Rating & prenotazioni
    val averageEvaluation: Double?,        // media delle valutazioni (>0), null se assenti
    val ratingsCount: Long,                // quante valutazioni >0

    val totalReservationsCount: Long,      // tutte le past_reservations del veicolo
    val completedReservationsCount: Long,
    val canceledReservationsCount: Long,
    val deletedReservationsCount: Long,

    // Durate / rotte / ultimo consegnato
    val averagePlannedDurationDays: Double?, // media giorni (scheduled_end - start)
    val mostFrequentRoute: RouteStat?,       // rotta più frequente (pickup -> dropoff)
    val lastReservationDeliveredAt: Date?,   // ultima consegna (delivered_date)

    // Manutenzioni
    val maintenancePendingCount: Long,
    val maintenanceCompletedCount: Long,
)

data class RouteStat(
    val pickup: String,
    val dropoff: String,
    val count: Long
)

data class LastEvaluationDTO(
    val deliveredAt: Date,
    val score: Int,
    val description: String?
)
