package it.polito.wa2.trackingservice.dtos


import it.polito.wa2.trackingservice.entities.TrackingData
import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

@Validated
data class TrackingDataDTO(

    @field:NotNull(message = "carId cannot be null")
    @field:Pattern(
        regexp = "^[a-zA-Z0-9]+$",
        message = "carId must contain only letters and numbers"
    )
    val carId: String,

    @field:NotNull(message = "longitude cannot be null")
    @field:DecimalMin(value = "-180.0", message = "Longitude must be greater than or equal to -180.0")
    @field:DecimalMax(value = "180.0", message = "Longitude must be less than or equal to 180.0")
    val longitude: Double,

    @field:NotNull(message = "latitude cannot be null")
    @field:DecimalMin(value = "-90.0", message = "Latitude must be greater than or equal to -90.0")
    @field:DecimalMax(value = "90.0", message = "Latitude must be less than or equal to 90.0")
    val latitude: Double,

    @field:NotNull(message = "speed cannot be null")
    val speed: Double,

    @field:NotNull(message = "latitude cannot be null")
    @field:Min(value = 0, message = "Invalid guideStyle")
    @field:Max(value = 1, message = "Invalid guideStyle")
    val fuel:Double,

    @field:NotNull(message = "latitude cannot be null")
    @field:Min(value = 1, message = "Invalid guideStyle")
    @field:Max(value = 3, message = "Invalid guideStyle")
    val guideStyle:Int,

    @field:NotNull(message = "tracking time cannot be null")
    val trackingTime: String,

    )

fun TrackingDataDTO.toEntity(): TrackingData {
    return TrackingData(
        carId = this.carId,
        trackingRegistrationTime =  LocalDateTime.parse(this.trackingTime),
        longitude = this.longitude,
        latitude = this.latitude,
        speed = this.speed,
        fuel = this.fuel,
        guideStyle = this.guideStyle,
    )
}


fun TrackingData.toDTO():TrackingDataDTO {
    return TrackingDataDTO(
        carId = this.carId,
        longitude = this.longitude,
        latitude = this.latitude,
        speed = this.speed,
        fuel = this.fuel,
        guideStyle = this.guideStyle,
        trackingTime = this.trackingRegistrationTime.toString()
    )
}
