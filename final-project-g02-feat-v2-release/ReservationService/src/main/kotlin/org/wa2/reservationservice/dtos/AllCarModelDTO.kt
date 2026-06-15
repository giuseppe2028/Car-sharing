package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.enums.DriveTrain
import org.wa2.reservationservice.enums.EngineType
import org.wa2.reservationservice.enums.Transmission
import org.wa2.reservationservice.validators.EnumValidator

@Validated
data class AllCarModelDTO(
    val id: Long,
    val brand: String,
    val model: String,
    val modelYear: Int,
    val seats: Int,
    val engineType: String,
    val transmission: String,
    val dailyPrice: Double,
    val category:String
    )

fun CarModel.toAllCarModelDTO() = AllCarModelDTO(
    id = this.id,
    brand = this.brand,
    model = this.model,
    modelYear = this.modelYear,
    seats = this.seats,
    engineType = this.engineType,
    transmission = this.transmission,
    dailyPrice = this.dailyPrice,
    category = this.category
)
