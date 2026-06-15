package org.wa2.reservationservice.dtos

data class ReassignVehicleRequest(
    val newVehicleId: Long
)

data class ReassignVehicleResponse(
    val message: String,
    val oldVehicleId: Long,
    val newVehicleId: Long,
    val reservationId: Long
)