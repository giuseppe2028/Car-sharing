package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.exceptions.CarModelNotFoundException
import org.wa2.reservationservice.validators.EnumValidator

data class ModifyVehicleDTO (

    @field:NotBlank(message = "car model cannot be blank")
    var carModel: String,

    @field:NotBlank(message = "license plate cannot be blank")
    var licensePlate: String,

    @field:NotNull(message = "pending cleaning cannot be null")
    val pendingCleaning:Boolean,

    @field:NotNull(message = "pending repairs cannot be null")
    val pendingRepairs:Boolean,

    @field:NotBlank(message = "vin cannot be blank")
    @Size(min = 17, max = 17, message = "vin should be exactly 17 characters long")
    val vin:String,

    @field:NotNull(message = "Kilometers travelled cannot be null")
    @field:Min(value = 0, message = "Kilometers travelled cannot be negative")
    val kilometersTravelled: Double?,

    @field:NotNull(message = "reservations cannot be null")
    val minimumScore:Int,

    @field:NotNull(message = "Vehicle id must be greater than zero")
    val id: Long
)

fun ModifyVehicleDTO.toEntity(carModel:CarModel,vehicle:Vehicle): Vehicle = Vehicle(
    id = id,
    carModel = carModel,
    licensePlate = vehicle.licensePlate,
    vin = vehicle.vin,
    kilometersTravelled = this.kilometersTravelled ?: vehicle.kilometersTravelled,
    pendingRepairs = vehicle.pendingRepairs,
    pendingCleaning = vehicle.pendingCleaning,
    pastDefects = vehicle.pastDefects,
    vehicleNotes = vehicle.vehicleNotes,
)

fun Vehicle.toModifyVehicleDTO(): ModifyVehicleDTO = ModifyVehicleDTO(
    id = this.id,
    carModel = this.carModel?.model ?: throw CarModelNotFoundException("Car model not found"),
    vin = this.vin,
    licensePlate = this.licensePlate,
    kilometersTravelled = this.kilometersTravelled,
    pendingRepairs = this.pendingRepairs,
    pendingCleaning = this.pendingCleaning,
    minimumScore = this.minimumScore,
)




