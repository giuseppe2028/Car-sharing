package org.wa2.usermanagementservice.integration.services

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.wa2.usermanagementservice.dtos.*
import org.wa2.usermanagementservice.exceptions.DuplicateUserException
import org.wa2.usermanagementservice.exceptions.ForbiddenResourceUserException
import org.wa2.usermanagementservice.exceptions.UserNotFoundException
import org.wa2.usermanagementservice.integration.IntegrationTest
import org.wa2.usermanagementservice.repositories.UserRepository
import org.wa2.usermanagementservice.services.UserService
import java.sql.Date

@Transactional
class UserServiceTest : IntegrationTest() {

    @Autowired
    private lateinit var userService: UserService

    @Autowired
    private lateinit var userRepository: UserRepository



    val createUserDTOCustomer = CreateUserDTO(
        id = 1,
        username = "user",
        name = "name",
        surname = "surname",
        mail = "mail-user@gmail.com",
        drivingLicense = "drivingLicense",
        birthdate = Date.valueOf("2004-06-18"),
        role = "CUSTOMER"
    )

    val createUserDTOAdmin = CreateUserDTO(
        id = 2,
        username = "admin",
        name = "admin-name",
        surname = "admin-surname",
        mail = "admin@gmail.com",
        drivingLicense = "admin-license",
        birthdate = Date.valueOf("2000-01-01"),
        role = "ADMIN"
    )

    @Test
    fun `get user by id - success`() {
        val createUserDTO = userService.createUser(createUserDTOCustomer)

        val userFound = userService.getUserById(createUserDTO.id)

        assertNotNull(userFound)
        assertEquals(createUserDTO.id, userFound.id)
        assertEquals(createUserDTOCustomer.username, userFound.username)
        assertEquals(createUserDTOCustomer.name, userFound.name)
        assertEquals(createUserDTOCustomer.mail, userFound.mail)
    }

    @Test
    fun `get user by id - not found`() {
        val nonExistentId = 9999L
        assertThrows<UserNotFoundException> {
            userService.getUserById(nonExistentId)
        }
    }

    @Test
    fun `get user by username - success`() {
        userService.createUser(createUserDTOCustomer)

        val userFound = userService.getUserByUsername(createUserDTOCustomer.username)

        assertNotNull(userFound)
        assertEquals(createUserDTOCustomer.username, userFound.username)
        assertEquals(createUserDTOCustomer.name, userFound.name)
        assertEquals(createUserDTOCustomer.mail, userFound.mail)
    }

    @Test
    fun `get user by username - not found`() {
        val nonExistentUsername = "nonexistentuser"
        assertThrows<UserNotFoundException> {
            userService.getUserByUsername(nonExistentUsername)
        }
    }

    @Test
    fun `create user - success`() {
        val result = userService.createUser(createUserDTOAdmin)

        assertNotNull(result)
        assertEquals(createUserDTOAdmin.username, result.username)
        assertEquals(createUserDTOAdmin.name, result.name)
        assertEquals(createUserDTOAdmin.surname, result.surname)
        assertEquals(createUserDTOAdmin.mail, result.mail)
        assertEquals(createUserDTOAdmin.drivingLicense, result.drivingLicense)
        assertEquals(createUserDTOAdmin.birthdate, result.birthdate)
        assertEquals(createUserDTOAdmin.role, result.role)
    }

    @Test
    fun `create user - duplicate username`() {
        userService.createUser(createUserDTOCustomer)

        val duplicateUser = createUserDTOCustomer.copy(
            id = 3,
            mail = "another-mail@gmail.com",
            drivingLicense = "another-license"
        )

        assertThrows<DuplicateUserException> {
            userService.createUser(duplicateUser)
        }
    }

    @Test
    fun `create user - duplicate email`() {
        userService.createUser(createUserDTOCustomer)

        val duplicateUser = createUserDTOCustomer.copy(
            id = 3,
            username = "another-username",
            drivingLicense = "another-license"
        )

        assertThrows<DuplicateUserException> {
            userService.createUser(duplicateUser)
        }
    }

    @Test
    fun `create user - duplicate driving license`() {
        userService.createUser(createUserDTOCustomer)

        val duplicateUser = createUserDTOCustomer.copy(
            id = 3,
            username = "another-username",
            mail = "another-mail@gmail.com"
        )

        assertThrows<DuplicateUserException> {
            userService.createUser(duplicateUser)
        }
    }

    @Test
    fun `modify user - success`() {
        val createdUser = userService.createUser(createUserDTOCustomer)

        val modifyUserDTO = ModifyUserDTO(
            id = createdUser.id,
            username = "modified-username",
            mail = "modified-mail@gmail.com",
            drivingLicense = "modified-license",
            birthdate = Date.valueOf("2004-06-18"),
        )

        val modifiedUser = userService.modifyUser(modifyUserDTO, createdUser.id)

        assertNotNull(modifiedUser)
        assertEquals(modifyUserDTO.id, modifiedUser.id)
        assertEquals(modifyUserDTO.username, modifiedUser.username)
        assertEquals(modifyUserDTO.mail, modifiedUser.mail)
        assertEquals(modifyUserDTO.drivingLicense, modifiedUser.drivingLicense)
    }

    @Test
    fun `modify user - id mismatch`() {
        val createdUser = userService.createUser(createUserDTOCustomer)

        val modifyUserDTO = ModifyUserDTO(
            id = 999L, // Different from path ID
            username = "modified-username",
            mail = "modified-mail@gmail.com",
            drivingLicense = "modified-license",
            birthdate = Date.valueOf("2004-06-18"),
        )

        assertThrows<ResponseStatusException> {
            userService.modifyUser(modifyUserDTO, createdUser.id)
        }
    }

    @Test
    fun `modify user - not found`() {
        val nonExistentId = 9999L

        val modifyUserDTO = ModifyUserDTO(
            id = nonExistentId,
            username = "modified-username",
            mail = "modified-mail@gmail.com",
            drivingLicense = "modified-license",
            birthdate = Date.valueOf("2004-06-18"),
        )

        assertThrows<UserNotFoundException> {
            userService.modifyUser(modifyUserDTO, nonExistentId)
        }
    }

    @Test
    fun `delete user - success`() {
        val createdUser = userService.createUser(createUserDTOCustomer)

        userService.deleteUser(createdUser.id)

        assertThrows<UserNotFoundException> {
            userService.getUserById(createdUser.id)
        }
    }

    @Test
    fun `delete user - not found`() {
        val nonExistentId = 9999L

        assertThrows<UserNotFoundException> {
            userService.deleteUser(nonExistentId)
        }
    }

    @Test
    fun `check eligibility - success`() {
        val createdUser = userService.createUser(createUserDTOCustomer)

        val eligibility = userService.checkEligibility(createdUser.id)

        assertNotNull(eligibility)
        assertEquals(createdUser.id, eligibility.userId)
        assertNotNull(eligibility.reliabilityScore)
        assertNotNull(eligibility.numRentals)
    }

    @Test
    fun `check eligibility - user not found`() {
        val nonExistentId = 9999L

        assertThrows<UserNotFoundException> {
            userService.checkEligibility(nonExistentId)
        }
    }

    @Test
    fun `patch user - success`() {
        val createdUser = userService.createUser(createUserDTOCustomer)

        val patchDTO = PatchElegibilityDTO(
            reliabilityScore = 95,
            numRentals = 10,
            userId = createdUser.id
        )

        val patchedUser = userService.patchUser(patchDTO, createdUser.id)

        assertNotNull(patchedUser)
        assertEquals(patchDTO.reliabilityScore, patchedUser.reliabilityScore)
        assertEquals(patchDTO.numRentals, patchedUser.numRentals)
    }

    @Test
    fun `patch user - not found`() {
        val nonExistentId = 9999L

        val patchDTO = PatchElegibilityDTO(
            reliabilityScore = 95,
            numRentals = 10,
            userId = 1
        )

        assertThrows<UserNotFoundException> {
            userService.patchUser(patchDTO, nonExistentId)
        }
    }
}