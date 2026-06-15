package org.wa2.reservationservice.dtos.ReservationDTOs

import org.wa2.reservationservice.entities.ActiveReservationModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class VehicleDatesDTO(
    val startDate: LocalDate,
    val scheduledDate: LocalDate,
)

fun ActiveReservationModel.toVehicleDatesDTO() = VehicleDatesDTO(startDate = this.startDate, scheduledDate = this.scheduledEndDate)