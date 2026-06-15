package org.wa2.reservationservice.dtos

import org.wa2.reservationservice.enums.VehicleRecommendation

data class OptimizedVehicleDTO(
    val id: Long,
    val licensePlate: String,
    val carModel: String,
    val availability: String,
    val kilometersTravelled: Double,
    val minimumScore: Int,
    val pendingCleaning: Boolean,
    val pendingRepairs: Boolean,

    val optimizationScore: Double,
    val mileageScore: Double,
    val utilizationScore: Double,
    val maintenanceScore: Double,
    val availabilityScore: Double,

    val daysSinceLastUse: Long?,
    val averageDailyKm: Double?,
    val upcomingMaintenanceInDays: Long?,
    val totalReservationsLast30Days: Int,
    val recommendation: VehicleRecommendation,
    val reasonForRecommendation: String
)