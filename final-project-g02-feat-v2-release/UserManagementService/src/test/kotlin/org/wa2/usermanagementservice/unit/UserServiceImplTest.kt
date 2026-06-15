package org.wa2.usermanagementservice.unit

import io.mockk.*
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.web.server.ResponseStatusException
import org.wa2.usermanagementservice.dtos.CreateUserDTO
import org.wa2.usermanagementservice.dtos.ModifyUserDTO
import org.wa2.usermanagementservice.dtos.PatchElegibilityDTO
import org.wa2.usermanagementservice.entities.User
import org.wa2.usermanagementservice.exceptions.DuplicateUserException
import org.wa2.usermanagementservice.exceptions.ForbiddenResourceUserException
import org.wa2.usermanagementservice.exceptions.UserNotFoundException
import org.wa2.usermanagementservice.repositories.UserRepository
import org.wa2.usermanagementservice.services.UserServiceImpl
import java.sql.Date
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UserServiceImplTest {

    /**
     * getUserById
     */
    @Test
    fun `getUserById - provide existing user id, should return valid UserDTO`() {

        val id: Long = 1L
        val user = User(
            id = id,
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 5,
            numRentals = 10,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val repo = mockk<UserRepository>()
        every { repo.findUserById(id) } returns user

        val service = UserServiceImpl(repo)
        val dto = service.getUserById(id)

        assertEquals(dto.id, id)
        assertEquals(dto.name, "John")
        assertEquals(dto.surname, "Doe")
        assertEquals(dto.username, "johndoe")
        assertEquals(dto.mail, "john.doe@example.com")
        assertEquals(dto.birthdate, Date.valueOf("1990-01-01"))
        assertEquals(dto.drivingLicense, "DL123456")
        assertEquals(dto.reliabilityScore, 5)
        assertEquals(dto.numRentals, 10)

        verify(exactly = 1) {
            repo.findUserById(id)
        }
    }

    @Test
    fun `getUserById - provide non-existing user id, should throw UserNotFoundException`() {

        val id: Long = 2L
        val repo = spyk<UserRepository>()
        every { repo.findUserById(id) } returns null

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<UserNotFoundException> {
            service.getUserById(id)
        }
        Assertions.assertThat(exception.message).contains("Error: User with id $id not found")
        verify(exactly = 1) {
            repo.findUserById(id)
        }
    }

    /**
     * getUserByUsername
     */
    @Test
    fun `getUserByUsername - provide existing username, should return valid UserDTO`() {
        val username = "johndoe"
        val user = User(
            id = 1L,
            name = "John",
            surname = "Doe",
            username = username,
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 5,
            numRentals = 10,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val repo = mockk<UserRepository>()
        every { repo.findUserByUsername(username) } returns user

        val service = UserServiceImpl(repo)

        val dto = service.getUserByUsername(username)

        assertEquals(dto.id, 1L)
        assertEquals(dto.username, username)
        assertEquals(dto.name, "John")
        assertEquals(dto.surname, "Doe")
        assertEquals(dto.mail, "john.doe@example.com")
        assertEquals(dto.birthdate, Date.valueOf("1990-01-01"))
        assertEquals(dto.drivingLicense, "DL123456")
        assertEquals(dto.reliabilityScore, 5)
        assertEquals(dto.numRentals, 10)

        verify(exactly = 1) {
            repo.findUserByUsername(username)
        }
    }

    @Test
    fun `getUserByUsername - provide non-existing username, should throw UserNotFoundException`() {
        val username = "nonexistent"
        val repo = spyk<UserRepository>()
        every { repo.findUserByUsername(username) } returns null

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<UserNotFoundException> {
            service.getUserByUsername(username)
        }
        Assertions.assertThat(exception.message).contains("Error: User with username $username")
        verify(exactly = 1) {
            repo.findUserByUsername(username)
        }
    }

    /**
     * createUser
     */
    @Test
    fun `createUser - provide non-existing user details, should insert it`() {
        // ARRANGE
        val createUserDTO = CreateUserDTO(
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            id = 1L,
            role = "CUSTOMER"
        )

        val entity = User(
            id = 1L,
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val repo = mockk<UserRepository>()
        every { repo.existsUserByMail(createUserDTO.mail) } returns false
        every { repo.existsUserByUsername(createUserDTO.username) } returns false
        every { repo.existsUserByDrivingLicense(createUserDTO.drivingLicense) } returns false
        every { repo.save(any()) } returns entity

        val service = UserServiceImpl(repo)

        val createdUser = service.createUser(createUserDTO)

        assertEquals(createdUser.name, "John")
        assertEquals(createdUser.surname, "Doe")
        assertEquals(createdUser.username, "johndoe")
        assertEquals(createdUser.mail, "john.doe@example.com")
        assertEquals(createdUser.birthdate, Date.valueOf("1990-01-01"))
        assertEquals(createdUser.drivingLicense, "DL123456")

        verifySequence {
            repo.existsUserByMail(createUserDTO.mail)
            repo.existsUserByUsername(createUserDTO.username)
            repo.existsUserByDrivingLicense(createUserDTO.drivingLicense)
            repo.save(any())
        }
    }

    @Test
    fun `createUser - provide existing mail, should throw DuplicateUserException`() {
        // ARRANGE
        val createUserDTO = CreateUserDTO(
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            id = 1L,
            role = "CUSTOMER"
        )

        val repo = spyk<UserRepository>()
        every { repo.existsUserByMail(createUserDTO.mail) } returns true

        val service = UserServiceImpl(repo)

        // ACT & ASSERT
        val exception = assertFailsWith<DuplicateUserException> {
            service.createUser(createUserDTO)
        }
        Assertions.assertThat(exception.message).contains("Error: User with drivingLicense ${createUserDTO.drivingLicense} or username ${createUserDTO.username} or e-mail ${createUserDTO.mail} already exists")

        verify(exactly = 1) {
            repo.existsUserByMail(createUserDTO.mail)
        }
        verify(exactly = 0) {
            repo.save(any())
        }
    }

    @Test
    fun `createUser - provide existing username, should throw DuplicateUserException`() {
        val createUserDTO = CreateUserDTO(
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            id = 1L,
            role ="CUSTOMER"
        )

        val repo = spyk<UserRepository>()
        every { repo.existsUserByMail(createUserDTO.mail) } returns false
        every { repo.existsUserByUsername(createUserDTO.username) } returns true

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<DuplicateUserException> {
            service.createUser(createUserDTO)
        }
        Assertions.assertThat(exception.message).contains("Error: User with drivingLicense ${createUserDTO.drivingLicense} or username ${createUserDTO.username} or e-mail ${createUserDTO.mail} already exists")

        verify(exactly = 1) {
            repo.existsUserByMail(createUserDTO.mail)
            repo.existsUserByUsername(createUserDTO.username)
        }
        verify(exactly = 0) {
            repo.save(any())
        }
    }

    @Test
    fun `createUser - provide existing driving license, should throw DuplicateUserException`() {
        val createUserDTO = CreateUserDTO(
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            id = 1L,
            role ="CUSTOMER"
        )

        val repo = spyk<UserRepository>()
        every { repo.existsUserByMail(createUserDTO.mail) } returns false
        every { repo.existsUserByUsername(createUserDTO.username) } returns false
        every { repo.existsUserByDrivingLicense(createUserDTO.drivingLicense) } returns true

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<DuplicateUserException> {
            service.createUser(createUserDTO)
        }
        Assertions.assertThat(exception.message).contains("Error: User with drivingLicense ${createUserDTO.drivingLicense} or username ${createUserDTO.username} or e-mail ${createUserDTO.mail} already exists")

        verify(exactly = 1) {
            repo.existsUserByMail(createUserDTO.mail)
            repo.existsUserByUsername(createUserDTO.username)
            repo.existsUserByDrivingLicense(createUserDTO.drivingLicense)
        }
        verify(exactly = 0) {
            repo.save(any())
        }
    }

    /**
     * modifyUser
     */
    @Test
    fun `modifyUser - provide matching ids and valid fields, should modify user data`() {
        val id: Long = 1L
        val existingUser = User(
            id = id,
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 5,
            numRentals = 10,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val modifyUserDTO = ModifyUserDTO(
            id = id,
            username = "johndoe_updated",
            mail = "john.updated@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123457"
        )

        val updatedUser = User(
            id = id,
            name = "John",
            surname = "Doe",
            username = "johndoe_updated",
            mail = "john.updated@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123457",
            reliabilityScore = 5,
            numRentals = 10,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val repo = mockk<UserRepository>()
        every { repo.findUserById(id) } returns existingUser
        every { repo.save(any()) } returns updatedUser

        val service = UserServiceImpl(repo)

        val modifiedUser = service.modifyUser(modifyUserDTO, id)

        assertEquals(modifiedUser.id, id)
        assertEquals(modifiedUser.username, "johndoe_updated")
        assertEquals(modifiedUser.mail, "john.updated@example.com")
        assertEquals(modifiedUser.birthdate, Date.valueOf("1990-01-01"))
        assertEquals(modifiedUser.drivingLicense, "DL123457")
        assertEquals(modifiedUser.reliabilityScore, 5)
        assertEquals(modifiedUser.numRentals, 10)

        verifySequence {
            repo.findUserById(id)
            repo.save(any())
        }
    }

    @Test
    fun `modifyUser - provide mismatching ids, should throw ResponseStatusException`() {
        val userId: Long = 1L
        val modifyUserDTO = ModifyUserDTO(
            id = 2L,
            username = "johndoe_updated",
            mail = "john.updated@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123457"
        )

        val repo = spyk<UserRepository>()
        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<ResponseStatusException> {
            service.modifyUser(modifyUserDTO, userId)
        }
        Assertions.assertThat(exception.message).contains("ID mismatch between path and body")
        verify {
            repo wasNot Called
        }
    }

    @Test
    fun `modifyUser - provide non-existing user id, should throw UserNotFoundException`() {
        val id: Long = 3L
        val modifyUserDTO = ModifyUserDTO(
            id = id,
            username = "johndoe_updated",
            mail = "john.updated@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123457"
        )

        val repo = spyk<UserRepository>()
        every { repo.findUserById(id) } returns null

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<UserNotFoundException> {
            service.modifyUser(modifyUserDTO, id)
        }
        Assertions.assertThat(exception.message).contains("Error: User with id $id not found")
        verify(exactly = 1) {
            repo.findUserById(id)
        }
        verify(exactly = 0) {
            repo.save(any())
        }
    }

    /**
     * deleteUser
     */
    @Test
    fun `deleteUser - provide existing user id, should delete corresponding user`() {
        val id: Long = 1L

        val repo = spyk<UserRepository>()
        every { repo.existsUserById(id) } returns true
        every { repo.deleteById(id) } returns Unit

        val service = UserServiceImpl(repo)

        service.deleteUser(id)

        verifySequence {
            repo.existsUserById(id)
            repo.deleteById(id)
        }
    }

    @Test
    fun `deleteUser - provide non-existing user id, should throw UserNotFoundException`() {
        val id: Long = 3L

        val repo = spyk<UserRepository>()
        every { repo.existsUserById(id) } returns false

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<UserNotFoundException> {
            service.deleteUser(id)
        }
        Assertions.assertThat(exception.message).contains("Error: User with id $id not found")
        verify(exactly = 1) {
            repo.existsUserById(id)
        }
        verify(exactly = 0) {
            repo.deleteById(id)
        }
    }

    /**
     * checkEligibility
     */
    @Test
    fun `checkEligibility - provide existing user id, should return eligibility information`() {
        // ARRANGE
        val id: Long = 1L
        val user = User(
            id = id,
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 4,
            numRentals = 8,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val repo = mockk<UserRepository>()
        every { repo.findById(id) } returns Optional.of(user)

        val service = UserServiceImpl(repo)

        // ACT
        val eligibility = service.checkEligibility(id)

        // ASSERT
        assertEquals(eligibility.userId, id)
        assertEquals(eligibility.reliabilityScore, 4)
        assertEquals(eligibility.numRentals, 8)

        verify(exactly = 1) {
            repo.findById(id)
        }
    }

    @Test
    fun `checkEligibility - provide non-existing user id, should throw UserNotFoundException`() {
        // ARRANGE
        val id: Long = 3L

        val repo = spyk<UserRepository>()
        every { repo.findById(id) } returns Optional.empty()

        val service = UserServiceImpl(repo)

        // ACT & ASSERT
        val exception = assertFailsWith<UserNotFoundException> {
            service.checkEligibility(id)
        }
        Assertions.assertThat(exception.message).contains("User with ID $id not found")
        verify(exactly = 1) {
            repo.findById(id)
        }
    }

    /**
     * patchUser
     */
    @Test
    fun `patchUser - provide existing user id and valid eligibility data, should update user data`() {
        val id: Long = 1L
        val existingUser = User(
            id = id,
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 4,
            numRentals = 5,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val patchEligibilityDTO = PatchElegibilityDTO(
            reliabilityScore = 4,
            numRentals = 6,
            userId = id
        )

        val updatedUser = User(
            id = id,
            name = "John",
            surname = "Doe",
            username = "johndoe",
            mail = "john.doe@example.com",
            birthdate = Date.valueOf("1990-01-01"),
            drivingLicense = "DL123456",
            reliabilityScore = 4,
            numRentals = 6,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val repo = mockk<UserRepository>()
        every { repo.findUserById(id) } returns existingUser
        every { repo.save(any()) } returns updatedUser

        val service = UserServiceImpl(repo)

        val patchedUser = service.patchUser(patchEligibilityDTO, id)

        assertEquals(patchedUser.id, id)
        assertEquals(patchedUser.reliabilityScore, 4)
        assertEquals(patchedUser.numRentals, 6)
        assertEquals(patchedUser.name, "John")
        assertEquals(patchedUser.surname, "Doe")
        assertEquals(patchedUser.username, "johndoe")
        assertEquals(patchedUser.mail, "john.doe@example.com")
        assertEquals(patchedUser.birthdate, Date.valueOf("1990-01-01"))
        assertEquals(patchedUser.drivingLicense, "DL123456")

        verifySequence {
            repo.findUserById(id)
            repo.save(any())
        }
    }

    @Test
    fun `patchUser - provide non-existing user id, should throw UserNotFoundException`() {
        val id: Long = 3L
        val patchEligibilityDTO = PatchElegibilityDTO(
            reliabilityScore = 4,
            numRentals = 6,
            userId = id
        )

        val repo = spyk<UserRepository>()
        every { repo.findUserById(id) } returns null

        val service = UserServiceImpl(repo)

        val exception = assertFailsWith<UserNotFoundException> {
            service.patchUser(patchEligibilityDTO, id)
        }
        Assertions.assertThat(exception.message).contains("Error: User with id $id not found")
        verify(exactly = 1) {
            repo.findUserById(id)
        }
        verify(exactly = 0) {
            repo.save(any())
        }
    }
}