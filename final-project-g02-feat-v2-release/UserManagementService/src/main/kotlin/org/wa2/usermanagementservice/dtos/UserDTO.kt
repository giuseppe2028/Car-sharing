package org.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import org.wa2.usermanagementservice.entities.User
import org.wa2.usermanagementservice.enums.Role
import java.util.*

data class UserDTO(
    val id: Long,

    @field:NotNull(message = "Username cannot be null")
    val username: String,

    @field:NotNull(message = "Name cannot be null")
    val name: String,

    @field:NotNull(message = "Surname cannot be null")
    val surname: String,

    @field:NotNull(message = "Mail cannot be null")
    val mail: String,

    @field:NotNull(message = "DrivingLicense is required")
    val drivingLicense: String,

//    @field:NotNull(message = "Age is required")
    val birthdate: Date?,

    @field:NotNull(message = "Role required")
    val role: String,

    @field:NotNull(message = "reliabilityScore cannot be null")
    val reliabilityScore: Int,

    @field:NotNull(message = "numRentals cannot be null")
    val numRentals: Long,

    var billingAddress: String? = "",

    var country: String? = "",

    var zipCode: String? = "",


)

fun User.toDTO(): UserDTO = UserDTO(
    id = this.id,
    username = this.username,
    name = this.name,
    surname = this.surname,
    mail = this.mail,
    drivingLicense = this.drivingLicense,
    birthdate = this.birthdate,
    role = this.role,
    reliabilityScore = this.reliabilityScore,
    numRentals = this.numRentals,
    billingAddress = this.billingAddress,
    country = this.country,
    zipCode = this.zipCode,
)