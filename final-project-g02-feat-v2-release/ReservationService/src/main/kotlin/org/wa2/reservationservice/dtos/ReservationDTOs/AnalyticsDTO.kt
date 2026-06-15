// src/main/kotlin/org/wa2/reservationservice/dtos/AnalyticsDTOs/AnalyticsDTO.kt
package org.wa2.reservationservice.dtos.AnalyticsDTOs
import java.util.Date

data class AnalyticsDTO(
    val mostFrequentPickupCity: String?,
    val mostFrequentDropoffCity: String?,
    val averagePlannedDurationDays: Double,
    val completedCount: Long,
    val pendingCount: Long,
    val canceledCount: Long,
    val mostFrequentRoute: RouteStat?,
    val bestRatedVehicles: List<VehicleRating>,   // top N
    val worstRatedVehicles: List<VehicleRating>   // bottom N
)

data class RouteStat(
    val pickup: String,
    val dropoff: String,
    val count: Long
)

data class VehicleRating(
    val vehicleId: Long,
    val licensePlate: String?,
    val averageScore: Double,
    val ratingsCount: Long,
    val carModel: String?
)

data class LastDefectDTO(
    val date: Date,
    val description: String
)

data class LastEvaluationDTO(
    val deliveredAt: Date,
    val score: Int,
    val description: String?
)


data class VehicleAnalyticsDTO(
    // snapshot veicolo
    val vehicleId: Long,
    val licensePlate: String?,
    val availability: String?,
    val kilometersTravelled: Double,
    val pendingCleaning: Boolean,
    val pendingRepairsFlag: Boolean,
    val minimumScore: Int,

    // prenotazioni / rating
    val averageEvaluation: Double?,     // null se nessuna valutazione > 0
    val ratingsCount: Long,
    val meetsMinimumScore: Boolean,
    val totalReservationsCount: Long,
    val completedReservationsCount: Long,
    val canceledReservationsCount: Long,
    val deletedReservationsCount: Long,
    val activeReservationsOpenCount: Long, // prenotazioni attive per questo veicolo
    // durate & route
    val averagePlannedDurationDays: Double?, // media (scheduledEndDate - startDate) in giorni
    val mostFrequentRoute: RouteStat?,    // rotta più frequente per il veicolo
    val lastReservationDeliveredAt: Date?,   // ultima consegna
    val lastEvaluation: LastEvaluationDTO?,

    // manutenzioni
    val maintenancePendingCount: Long,
    val maintenanceCompletedCount: Long,
    val nextScheduledMaintenanceDate: Date?, // prossima manutenzione PENDING
    val daysSinceLastDelivery: Long?,    // giorni dall’ultima consegna (se c’è)
    // difetti
    val pastDefectsCount: Long,
    val lastDefect: LastDefectDTO?
)