package it.polito.wa2.trackingservice.utils

import java.time.Instant

//@Serializable
data class WayPoint(
   // @Serializable(with = InstantAsLongSerializer::class)
    val timestamp: Instant,
    val latitude: Double,
    val longitude: Double
){
    init {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90.0" }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180." }
    }
}