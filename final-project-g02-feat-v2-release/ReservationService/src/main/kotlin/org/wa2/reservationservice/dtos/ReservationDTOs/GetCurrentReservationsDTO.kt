package org.wa2.reservationservice.dtos.ReservationDTOs

import org.springframework.format.annotation.DateTimeFormat
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*


class GetCurrentReservationsDTO(
    var licensePlate:String,
    var reservationId:Long,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val startDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val scheduledEndDate:LocalDate,
    val reservationStatus: ReservationStatus,
    val pickupTime: LocalTime,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val releaseDate:Date? = null,
    val pickupAddress:String,
    val pickoffAddress:String,
    val userId:Long,
    val username: String,
    val vehicleId:Long,
    var createdAt: LocalDate,
    val reassignmentRequired: Boolean,
    val prePickupReminderSent:Boolean
)

fun ActiveReservationModel.toGetCurrentReservationsDTO(username: String) = GetCurrentReservationsDTO(
    licensePlate = this.vehicle.licensePlate,
    reservationId = this.id,
    startDate = this.startDate,
    scheduledEndDate = this.scheduledEndDate,
    pickupTime = this.pickupTime,
    createdAt = this.createdAt.toLocalDate(),
    releaseDate = this.releaseDate,
    pickupAddress = this.pickupAddress,
    pickoffAddress = this.pickoffAddress,
    userId = this.userId,
    vehicleId = this.vehicle.id,
    reservationStatus = this.status,
    reassignmentRequired = this.reassignmentRequired,
    username = username,
    prePickupReminderSent = this.prePickupReminderSent

)