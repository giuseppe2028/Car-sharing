package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.*
import jdk.jfr.BooleanFlag
import org.springframework.validation.annotation.Validated
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.exceptions.CarModelNotFoundException
import org.wa2.reservationservice.validators.EnumValidator

@Validated
data class CreateVehicleDTO(

    @field:NotBlank(message = "Car model cannot be blank")
    var carModel: String,

    @field:NotBlank(message = "License plate cannot be blank")
    @field:Size(max = 20, message = "License plate must be at most 20 characters long")
    var licensePlate: String,

    @field:NotBlank(message = "VIN cannot be blank")
    @field:Size(min = 17, max = 17, message = "VIN must be exactly 17 characters long")
    var vin: String,

    @field:Min(value = 0, message = "Kilometers travelled cannot be negative")
    val kilometersTravelled: Double,

    val pendingCleaning: Boolean = false,
    val pendingRepairs: Boolean = false,

    val pastDefects: List<PastDefectDTO> = listOf(),

    @field:Min(value = 0, message = "Minimum score must be between 0 and 5")
    @field:Max(value = 5, message = "Minimum score must be between 0 and 5")
    var minimumScore:Int
    )

fun CreateVehicleDTO.toEntity(carModel: CarModel):Vehicle {
    val v = Vehicle(
        carModel = carModel,
        licensePlate = this.licensePlate,
        vin = this.vin,
        kilometersTravelled = this.kilometersTravelled,
        pendingCleaning = this.pendingCleaning,
        pendingRepairs = this.pendingRepairs,
        minimumScore = this.minimumScore,
        id = 0L
    )
    val defects = this.pastDefects.map { it.toEntity(v) }.toMutableSet()
    v.pastDefects.addAll(defects)
    return v

}

fun Vehicle.toCreateVehicleDTO() = CreateVehicleDTO(
    carModel = this.carModel.model,
    licensePlate = licensePlate,
    vin = vin,
    pastDefects = this.pastDefects.map { it.toDTO() }.toList(),
    kilometersTravelled = kilometersTravelled,
    pendingCleaning = pendingCleaning,
    pendingRepairs = pendingRepairs,
    minimumScore = this.minimumScore,
)