package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.wa2.reservationservice.entities.*

data class AllVehicleDTO(
    val id:Long,

    @field:NotNull(message = "Car model ID cannot be null")
    val carModel: String,

    @field:NotBlank(message = "License plate cannot be blank")
    @field:Size(max = 20, message = "License plate must be at most 20 characters long")
    val licensePlate: String,

    @field:NotBlank(message = "VIN cannot be blank")
    @field:Size(max = 50, message = "VIN must be at most 50 characters long")
    val vin: String,

    @field:NotNull(message = "Availability status is required")
    val availability: String,

    @field:Min(value = 0, message = "Kilometers travelled cannot be negative")
    val kilometersTravelled: Double,

    val pendingCleaning: Boolean,

    val pendingRepairs: Boolean,

    val minimumScore:Int,

    val dailyPrice: Double,
)

fun Vehicle.toAllVehilceDTO(availability: String): AllVehicleDTO = AllVehicleDTO(
    id = this.id,
    carModel = this.carModel.model,
    licensePlate = this.licensePlate,
    vin = this.vin,
    availability = availability,
    kilometersTravelled = this.kilometersTravelled,
    pendingCleaning = this.pendingCleaning,
    pendingRepairs = this.pendingRepairs,
    minimumScore = this.minimumScore,
    dailyPrice = this.carModel.dailyPrice
)
