package org.wa2.reservationservice.dtos

import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.enums.DriveTrain
import org.wa2.reservationservice.enums.EngineType
import org.wa2.reservationservice.enums.Transmission
import org.wa2.reservationservice.validators.EnumValidator

@Validated
data class CarModelDTO(
    val id: Long,

    @field:NotBlank(message = "Brand cannot be blank")
    val brand: String,

    @field:NotBlank(message = "Model cannot be blank")
    val model: String,

    @field:Min(value = 1886, message = "Model year must be at least 1886") // First car invented in 1886
    @field:Max(value = 2100, message = "Model year cannot be in the far future")
    val modelYear: Int,

    @field:NotNull
    val segment: String?,

    val infotainmentOptions: List<String> = emptyList(),
    val safetyFeatures: List<String> = emptyList(),

    @field:Min(value = 2, message = "Doors must be at least 2")
    @field:Max(value = 6, message = "Doors cannot be more than 6")
    val doors: Int,

    @field:Min(value = 1, message = "Seating capacity must be at least 1")
    val seats: Int,

    @field:Min(value = 0, message = "Luggage capacity cannot be negative")
    val luggageCapacity: Int,

    @field:NotBlank(message = "Category cannot be blank")
    val category: String,

    @field:NotNull(message = "Engine type is required")
    @field:EnumValidator(enumClass = EngineType::class, message = "Invalid Engine type")
    val engineType: String,

    @field:NotNull(message = "Transmission type is required")
    @field:EnumValidator(enumClass = Transmission::class, message = "Invalid transmission type")
    val transmission: String,

    @field:NotNull(message = "Drivetrain type is required")
    @field:EnumValidator(enumClass = DriveTrain::class, message = "Invalid drivetrain type")
    val drivetrain: String,

    @field:Min(value = 0, message = "Displacement cannot be negative")
    val displacement: Double,


    val airConditioning: Boolean,

    @field:DecimalMin(value = "0.0", inclusive = false, message = "Daily price must be greater than 0")
    val dailyPrice: Double,

    )

fun CarModel.toDTO() = CarModelDTO(
    id = this.id,
    brand = this.brand,
    model = this.model,
    modelYear = this.modelYear,
    segment = this.segment,
    infotainmentOptions = this.infotainmentOptions ?: emptyList(),
    safetyFeatures = this.safetyFeatures ?: emptyList(),
    doors = this.doors,
    seats = this.seats,
    luggageCapacity = this.luggageCapacity,
    category = this.category,
    engineType = this.engineType,
    transmission = this.transmission,
    drivetrain = this.drivetrain,
    displacement = this.displacement,
    airConditioning = this.airConditioning,
    dailyPrice = this.dailyPrice,
)

fun CarModelDTO.toEntity(): CarModel {
    return CarModel(
        id=this.id,
        brand = this.brand,
        model = this.model,
        modelYear = this.modelYear,
        segment = this.segment,
        doors = this.doors,
        infotainmentOptions = this.infotainmentOptions,
        safetyFeatures = this.safetyFeatures,
        seats = this.seats,
        luggageCapacity = this.luggageCapacity,
        category = this.category,
        engineType = this.engineType,
        transmission = this.transmission,
        drivetrain = this.drivetrain,
        displacement = this.displacement,
        airConditioning = this.airConditioning,
        dailyPrice = this.dailyPrice,
    )
}