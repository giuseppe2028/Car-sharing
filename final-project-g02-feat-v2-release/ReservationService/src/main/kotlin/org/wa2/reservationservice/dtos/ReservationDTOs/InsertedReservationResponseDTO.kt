package org.wa2.reservationservice.dtos.ReservationDTOs

data class InsertedReservationResponseDTO(
    val message: String,
    val reservation: GetCurrentReservationDTO
)