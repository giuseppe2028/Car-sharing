package org.wa2.reservationservice.dtos.ReservationDTOs

import org.springframework.format.annotation.DateTimeFormat
import org.wa2.reservationservice.entities.PastReservationModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class SummaryPastReservationDTO(
    val id:Long,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val startDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val scheduledEndDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val releaseDate:Date? = null,
    val pickupAddress:String,
    val pickoffAddress:String,
    val userId:Long,
    val vehicleId:Long,
    val amount:Double,
    val paymentStatus:String,
    val billingAddress:String,
    val country:String,
    val zipCode:String,
    val paymentSystem:String,
    val reservationStatus: String,
)

fun PastReservationModel.toSummaryReservationDTO() = GetPastReservationDTO(
    id = this.id,
    startDate = this.startDate,
    scheduledEndDate = this.scheduledEndDate,
    pickupAddress = this.pickupAddress,
    pickoffAddress = this.pickoffAddress,
    userId = this.userId,
    deliveredDate = this.deliveredDate,
    licensePlate = this.vehicle?.licensePlate,
    vehicleEvaluation = this.vehicleEvaluation,
    status = this.status,
    evaluationDescription = this.evaluationDescription,
)