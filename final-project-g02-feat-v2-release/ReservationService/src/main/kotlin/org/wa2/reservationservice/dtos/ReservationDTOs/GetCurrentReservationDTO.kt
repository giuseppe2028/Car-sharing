package org.wa2.reservationservice.dtos.ReservationDTOs

import jakarta.validation.constraints.NotNull
import org.springframework.format.annotation.DateTimeFormat
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

data class GetCurrentReservationDTO(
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
    val reservationStatus: ReservationStatus,
)

fun ActiveReservationModel.toGetCurrentReservationDTO() = GetCurrentReservationDTO(
    id = this.id,
    startDate = this.startDate,
    scheduledEndDate = this.scheduledEndDate,
    pickupTime = this.pickupTime,
    releaseDate = this.releaseDate,
    pickupAddress = this.pickupAddress,
    pickoffAddress = this.pickoffAddress,
    userId = this.userId,
    vehicleId = this.vehicle.id,
    reservationStatus = this.status
)

fun GetCurrentReservationDTO.toEntity(assignedVehicle: Vehicle):ActiveReservationModel {

    return   ActiveReservationModel(
        startDate = this.startDate,
        scheduledEndDate = this.scheduledEndDate,
        pickupTime = this.pickupTime,
        pickupAddress = this.pickupAddress,
        userId = this.userId,
        vehicle = assignedVehicle,
        pickoffAddress = this.pickoffAddress,
        requestedCarModel = assignedVehicle.carModel,
    )
}