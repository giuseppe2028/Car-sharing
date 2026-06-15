package org.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.NotNull
import org.wa2.usermanagementservice.entities.User
import org.wa2.usermanagementservice.enums.Role
import java.util.*

data class ModifyUserDTO(

    @field:NotNull(message = "User id must be greater than zero")
    val id: Long,

//    @field:NotNull(message = "Username cannot be null")
//    val username: String,

//    @field:NotNull(message = "Mail cannot be null")
//    val mail: String,

    @field:NotNull(message = "DrivingLicense is required")
    val drivingLicense: String,

//    @field:NotNull(message = "Age is required")
//    val birthdate: Date,

    )

fun User.toModifyUserDTO(): ModifyUserDTO = ModifyUserDTO(
    id = this.id,
//    username = this.username,
//    mail = this.mail,
    drivingLicense = this.drivingLicense,
//    birthdate = this.birthdate,
)

fun ModifyUserDTO.toEntity(user: User):User {
    val u = User(
        id = user.id,
        username = user.username,
        name = user.name,
        surname = user.surname,
        mail = user.mail,
        drivingLicense = this.drivingLicense,
        birthdate = user.birthdate,
        role = user.role,
        reliabilityScore = user.reliabilityScore,
        numRentals = user.numRentals,
        billingAddress = user.billingAddress,
        country = user.country,
        zipCode = user.zipCode,
    )
    return u
}