package org.wa2.reservationservice.dtos

import java.time.LocalDate
import java.util.*


sealed interface Event {
    val aggKey: String
}

data class MaintenanceEvent(
    val id: Long,
    val event: String,              // es. "MaintenanceUpserted"
    val vehicle_id: String,              // es. "MaintenanceUpserted"
    val request_date: Long?,              // ISO-8601
    val end_date: Long?,
    val description: String?,
    val status: String?, // PENDING | COMPLETED | ...
    val scheduled_maintenance_date: String? = null
): Event {
    override val aggKey: String
        get() = id.toString()
}


data class ReservationEvent(
    val id: Long,
    val userId: Long,
    val vehicleId: Long?,
    val licensePlate: String?,
    val carModel: String?,
    val pickupAddress: String,
    val dropoffAddress: String,
    val startDate: LocalDate,
    val scheduledEndDate: LocalDate,
    val deliveredDate: LocalDate,          // null se non ancora consegnata
    val status: String,                // COMPLETED, CANCELED, DELETED, ecc.
    val evaluationScore: Int?,         // solo se disponibile
    val evaluationDescription: String?,
    val event: String?,
    val kilometersTravelled: Double
): Event {
    override val aggKey: String
        get() = id.toString()
}

data class VehicleEvent(
    val id: Long,
    val licensePlate: String,
    val availability: String,
    val kilometersTravelled: Double,
    val pendingCleaning: Boolean,
    val pendingRepairsFlag: Boolean,
    val minimumScore: Int
): Event {
    override val aggKey: String
        get() = id.toString()
}
