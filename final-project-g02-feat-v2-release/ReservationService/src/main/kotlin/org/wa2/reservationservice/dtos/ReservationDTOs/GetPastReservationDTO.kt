package org.wa2.reservationservice.dtos.ReservationDTOs

import org.springframework.format.annotation.DateTimeFormat
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date


class GetPastReservationDTO(
    val id: Long,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val startDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val scheduledEndDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val deliveredDate: Date,
    val pickupAddress:String,
    val pickoffAddress:String,
    val userId:Long,
    val licensePlate:String?,
    val vehicleEvaluation:Int,
    val status: ReservationStatus,
    val evaluationDescription:String
)

fun PastReservationModel.toGetPastReservationDTO() = GetPastReservationDTO(
    id = this.id,
    startDate = this.startDate,
    scheduledEndDate = this.scheduledEndDate,
    deliveredDate = this.deliveredDate,
    pickupAddress = this.pickupAddress,
    pickoffAddress = this.pickoffAddress,
    userId = this.userId,
    licensePlate = this.vehicle?.licensePlate,
    status = this.status,
    evaluationDescription = this.evaluationDescription,
    vehicleEvaluation = this.vehicleEvaluation,
)