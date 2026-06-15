package org.wa2.reservationservice.dtos.ReservationDTOs

import org.springframework.format.annotation.DateTimeFormat
import org.wa2.reservationservice.entities.ActiveReservationModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

data class SummaryActiveReservationDTO(
    val id:Long,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val startDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val scheduledEndDate: LocalDate,
    val pickupTime: LocalTime,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val releaseDate:Date? = null,
    val pickupAddress:String,
    val pickoffAddress:String,
    val userId:Long,
    val vehicleId:Long,
    val amount:Double,
    val paymentStatus:String,
    val reservationStatus:String,
    val billingAddress:String,
    val country:String,
    val zipCode:String,
    val paymentSystem:String,
)

fun ActiveReservationModel.toSummaryReservationDTO() = GetCurrentReservationDTO(
    id = this.id,
    startDate = this.startDate,
    scheduledEndDate = this.scheduledEndDate,
    releaseDate = this.releaseDate,
    pickupAddress = this.pickupAddress,
    pickoffAddress = this.pickoffAddress,
    userId = this.userId,
    vehicleId = this.vehicle.id,
    reservationStatus = this.status,
    pickupTime = this.pickupTime,
)