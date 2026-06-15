package org.wa2.reservationservice.dtos.ReservationDTOs

data class CheckoutResponseDTO(
    val message: String,
    val reservationId: Long,
    val vehicleId: Long,
    val customerReliabilityImpact: String,
    val maintenanceRequired: Boolean,
    val affectedReservationsCount: Int,
    val reassignmentWarning: String?,
    val maintenanceRecordsCreated: Int = 0
)