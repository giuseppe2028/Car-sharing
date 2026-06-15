package org.wa2.usermanagementservice.integration.repositories

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.wa2.usermanagementservice.entities.User
import org.wa2.usermanagementservice.integration.IntegrationTest
import org.wa2.usermanagementservice.repositories.UserRepository
import java.sql.Date
import java.time.LocalDateTime

@Transactional
class UserRepositoryTest : IntegrationTest() {

    @Autowired
    private lateinit var userRepository: UserRepository

    @BeforeEach
    fun cleanBefore() {
        userRepository.deleteAll()
    }


    @AfterEach
    fun cleanAfter() {
        userRepository.deleteAll()
    }

    @Test
    fun `save and findUserById works correctly`() {
        val user = User(
            username = "testuser1",
            mail = "test1@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL12345",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456",

        )

        val savedUser = userRepository.save(user)
        val foundUser = userRepository.findUserById(savedUser.id)

        assertNotNull(foundUser)
        assertEquals("testuser1", foundUser?.username)
        assertEquals("test1@example.com", foundUser?.mail)
    }

    @Test
    fun `findUserByUsername works correctly`() {
        val user = User(
            username = "testuser2",
            mail = "test2@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL12345",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        userRepository.save(user)
        val foundUser = userRepository.findUserByUsername("testuser2")

        assertNotNull(foundUser)
        assertEquals("test2@example.com", foundUser?.mail)
    }

    @Test
    fun `existsUserByDrivingLicense works correctly`() {
        val user = User(
            username = "testuser1",
            mail = "test1@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL54321",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        userRepository.save(user)

        assertTrue(userRepository.existsUserByDrivingLicense("DL54321"))
        assertFalse(userRepository.existsUserByDrivingLicense("nonexistent"))
    }

    @Test
    fun `existsUserByUsername works correctly`() {
        val user = User(
            username = "testuser4",
            mail = "test1@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL12345",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )
        userRepository.save(user)

        assertTrue(userRepository.existsUserByUsername("testuser4"))
        assertFalse(userRepository.existsUserByUsername("nonexistent"))
    }

    @Test
    fun `existsUserByMail works correctly`() {
        val user = User(
            username = "testuser1",
            mail = "test5@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL12345",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )
        userRepository.save(user)

        assertTrue(userRepository.existsUserByMail("test5@example.com"))
        assertFalse(userRepository.existsUserByMail("nonexistent@example.com"))
    }

    @Test
    fun `existsUserById works correctly`() {
        val user = User(
            username = "testuser1",
            mail = "test1@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL12345",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )
        val savedUser = userRepository.save(user)

        assertTrue(userRepository.existsUserById(savedUser.id))
        assertFalse(userRepository.existsUserById(99999))
    }

    @Test
    fun `deleteUserById works correctly`() {
        val user = User(
            username = "testuser1",
            mail = "test1@example.com",
            name = "Test",
            surname = "User",
            drivingLicense = "DL12345",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER",
            reliabilityScore = 0,
            numRentals = 0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )
        val savedUser = userRepository.save(user)
        assertTrue(userRepository.existsUserById(savedUser.id))

        userRepository.deleteUserById(savedUser.id)

        assertFalse(userRepository.existsUserById(savedUser.id))
        assertNull(userRepository.findUserById(savedUser.id))
    }
}