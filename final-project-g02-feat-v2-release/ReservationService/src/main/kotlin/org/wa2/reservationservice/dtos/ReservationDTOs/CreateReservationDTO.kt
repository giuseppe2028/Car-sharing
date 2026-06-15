package org.wa2.reservationservice.dtos.ReservationDTOs

import jakarta.validation.constraints.FutureOrPresent
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.BaseEntity
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.repositories.CarModelRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date

@Validated
data class CreateReservationDTO(

    @field:FutureOrPresent(message = "start date cannot be past")
    @field:NotNull(message = "start date is required")
    val startDate: LocalDate,

    @field:FutureOrPresent(message = "scheduled date cannot be past")
    @field:NotNull(message = "scheduled date is required")
    val scheduledEndDate: LocalDate,

    @field:NotNull(message = "pickup time cannot be null")
    val pickupTime: LocalTime,

    @field:NotBlank(message = "address cannot be blank")
    val pickupAddress: String,

    @field:NotBlank(message = "address cannot be blank")
    val pickoffAddress:String,

    @field:NotNull(message = "the userId cannot be null")
    val userId:Long,

    @field:NotNull(message = "the car model ID cannot be null")
    val carModelId: Long,

    @field:NotNull(message = "total amount cannot be null")
    val totalAmount:Double,

    @field:NotBlank(message = "billing address cannot be blank")
    @field:NotNull(message = "billing address cannot be null")
    val billingAddress:String,

    @field:NotBlank(message = "country cannot be blank")
    @field:NotNull(message = "country cannot be null")
    val country:String,

    @field:NotBlank(message = "zipCode cannot be blank")
    @field:NotNull(message = "zipCode cannot be null")
    val zipCode:String,
    )

fun CreateReservationDTO.toEntity(assignedVehicle: Vehicle, carModel: CarModel):ActiveReservationModel {

 return   ActiveReservationModel(
        startDate = this.startDate,
        scheduledEndDate = this.scheduledEndDate,
        pickupTime = this.pickupTime,
        pickupAddress = this.pickupAddress,
        userId = this.userId,
        vehicle = assignedVehicle,
        pickoffAddress = this.pickoffAddress,
        requestedCarModel = carModel,
    )
}