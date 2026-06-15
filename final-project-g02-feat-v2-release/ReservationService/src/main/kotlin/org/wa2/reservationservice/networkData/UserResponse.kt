package org.wa2.reservationservice.networkData

import java.util.*
import jakarta.persistence.*

data class UserResponse(
    val id: Long,
    val reliabilityScore:Int,
    val username:String,
    val name:String,
    val mail: String,
    val surname:String,
    val drivingLicense:String,
    val birthdate: Date,
    val role:String,
    val numRentals:Long
)

data class UserElegibilityResponse(
    val id: Long,
    val reliabilityScore: Int,
    val numRentals: Long,
)

data class UserModifyElegibilityRequest(
    val id: Long,
    val reliabilityScore:Int,
    val numRentals:Long
)




