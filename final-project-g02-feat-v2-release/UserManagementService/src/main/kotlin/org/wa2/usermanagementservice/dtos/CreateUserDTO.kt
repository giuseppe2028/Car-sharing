package org.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import org.wa2.usermanagementservice.entities.User
import org.wa2.usermanagementservice.enums.Role
import java.util.*

data class CreateUserDTO(
    val id: Long,

    @field:NotNull(message = "Username cannot be null")
    @field:NotEmpty(message = "Username cannot be empty")
    val username: String,

    @field:NotNull(message = "Name cannot be null")
    @field:NotEmpty(message = "Name cannot be empty")
    val name: String,

    @field:NotNull(message = "Surname cannot be null")
    @field:NotEmpty(message = "Surname cannot be empty")
    val surname: String,

    @field:NotNull(message = "Mail cannot be null")
    @field:Email(message = "Invalid Mail")
    val mail: String,

    @field:NotNull(message = "DrivingLicense is required")
    @field:NotEmpty(message = "DrivingLicense cannot be empty")
    val drivingLicense: String = "",

    @field:NotNull(message = "Age is required")
    val birthdate: Date,

    @field:NotNull(message = "Role required")
    @field:NotEmpty(message = "Role cannot be empty")
    val role: String

)

fun User.toCreateUserDTO(): CreateUserDTO = CreateUserDTO(
    id = this.id,
    username = this.username,
    name = this.name,
    surname = this.surname,
    mail = this.mail,
    drivingLicense = this.drivingLicense,
    birthdate = this.birthdate,
    role = this.role,
)

fun CreateUserDTO.toEntity():User {
    val u = User(
        id = 0L,
        username = this.username,
        name = this.name,
        surname = this.surname,
        mail = this.mail,
        drivingLicense = this.drivingLicense,
        birthdate = this.birthdate,
        role = this.role,
        reliabilityScore = 5,
        numRentals = 0,
        billingAddress = null,
        country = null,
        zipCode = null
    )
    return u
}