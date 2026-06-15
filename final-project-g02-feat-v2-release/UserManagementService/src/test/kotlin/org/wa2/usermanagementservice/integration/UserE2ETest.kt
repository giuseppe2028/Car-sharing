package org.wa2.usermanagementservice.integration

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.HttpClientErrorException
import org.wa2.usermanagementservice.dtos.*
import org.wa2.usermanagementservice.repositories.UserRepository
import java.sql.Date
import java.time.LocalDate
import java.util.*
import kotlin.test.fail

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
class UserE2ETest : IntegrationTest1() {

        @LocalServerPort
        private var port: Int = 0

        @Autowired
        private lateinit var restTemplate: TestRestTemplate

        @Autowired
        private lateinit var userRepository: UserRepository

        private fun getBaseUrl() = "http://localhost:$port"

        companion object {
            const val TEST_USERNAME = "testuser123"
            const val TEST_USER_ID = 1L
        }

        @BeforeEach
        fun cleanBefore() {
            userRepository.deleteAll()
        }


        @AfterEach
        fun cleanAfter() {
            userRepository.deleteAll()
        }

        @Test
        fun `test create user`() {
            val createUserDTO = CreateUserDTO(
                id = TEST_USER_ID,
                username = TEST_USERNAME,
                mail = "test@example.com",
                name = "Test User",
                surname = "Test Surname",
                drivingLicense = "drivingLicense",
                birthdate = Date.valueOf(LocalDate.now()),
                role = "CUSTOMER"
            )

            val response = restTemplate.postForEntity(
                "/api/v1/users",
                createUserDTO,
                CreateUserDTO::class.java
            )

            assertEquals(HttpStatus.CREATED, response.statusCode)
            assertNotNull(response.body)
            assertEquals(TEST_USERNAME, response.body?.username)
            assertEquals("test@example.com", response.body?.mail)
        }

        @Test
        fun `test get user by id`() {
            createTestUser()

            val response = restTemplate.getForEntity(
                "/api/v1/users/$TEST_USER_ID",
                UserDTO::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)
            assertEquals(TEST_USER_ID, response.body?.id)
            assertEquals(TEST_USERNAME, response.body?.username)
        }

        @Test
        fun `test get user by username`() {
            createTestUser()

            val response = restTemplate.getForEntity(
                "/api/v1/users/username/$TEST_USERNAME",
                UserDTO::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)
            assertEquals(TEST_USERNAME, response.body?.username)
        }

        @Test
        fun `test modify user`() {
            createTestUser()

            val modifyUserDTO = ModifyUserDTO(
                mail = "updated@example.com",
                drivingLicense = "updatedLicense",
                birthdate = Date.valueOf("2004-02-02"),
                username = "updateuser",
                id = TEST_USER_ID
            )

            val requestEntity = HttpEntity(modifyUserDTO)
            val response = restTemplate.exchange(
                "/api/v1/users/$TEST_USER_ID",
                HttpMethod.PUT,
                requestEntity,
                UserDTO::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)
            assertEquals(TEST_USER_ID, response.body?.id)
            assertEquals("updated@example.com", response.body?.mail)
        }

        @Test
        fun `test patch user eligibility`() {
            createTestUser()

            val eligibilityDTO = PatchElegibilityDTO(
                reliabilityScore = 4,
                userId = TEST_USER_ID,
                numRentals = 4
            )

            val requestEntity = HttpEntity(eligibilityDTO)
            val response = restTemplate.exchange(
                "/api/v1/users/$TEST_USER_ID",
                HttpMethod.PATCH,
                requestEntity,
                UserDTO::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)
            assertEquals(TEST_USER_ID, response.body?.id)
        }

        @Test
        fun `test get customer eligibility`() {
            createTestUser()

            val eligibilityDTO = PatchElegibilityDTO(
                reliabilityScore = 4,
                userId = TEST_USER_ID,
                numRentals = 4
            )
            val patchEntity = HttpEntity(eligibilityDTO)
            restTemplate.exchange(
                "/api/v1/users/$TEST_USER_ID",
                HttpMethod.PATCH,
                patchEntity,
                UserDTO::class.java
            )

            val response = restTemplate.getForEntity(
                "/api/v1/customers/$TEST_USER_ID/eligibility",
                EligibilityDTO::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)

        }

        @Test
        fun `test delete user`() {
            val uniqueId = 100L
            val uniqueUsername = "deleteUserTest"
            val user = createTestUser(userId = uniqueId, username = uniqueUsername)

            restTemplate.delete("/api/v1/users/${uniqueId}")

            val response = restTemplate.getForEntity(
                "/api/v1/users/${uniqueId}",
                String::class.java
            )

            assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        }

    @Test
    fun `test user create with duplicate username`() {
        val firstUser = CreateUserDTO(
            username = "duplicateUser_" + UUID.randomUUID().toString(),
            mail = "userDuplicateUsername@example.com",
            name = "First123",
            surname = "User123",
            id = 200L,
            drivingLicense = "drivingLicense1234",
            birthdate = Date.valueOf("2004-05-02"),
            role = "CUSTOMER"
        )

        val firstResponse = restTemplate.postForEntity(
            "/api/v1/users",
            firstUser,
            String::class.java
        )
        assertEquals(HttpStatus.CREATED, firstResponse.statusCode)

        val duplicateUser = CreateUserDTO(
            username = firstUser.username,
            mail = "second@example.com",
            name = "Duplicate",
            surname = "User",
            id = 201L,
            drivingLicense = "drivingLicense",
            birthdate = Date.valueOf("2004-02-02"),
            role = "CUSTOMER"
        )

        val response = restTemplate.postForEntity(
            "/api/v1/users",
            duplicateUser,
            String::class.java
        )
        assertEquals(HttpStatus.CONFLICT, response.statusCode)
    }

        @Test
        fun `test bad request when creating user with invalid data`() {
            val invalidUser = CreateUserDTO(
                username = "",
                mail = "notanemailaddress",
                name = "Invalid",
                surname = "User",
                id = 4L,
                drivingLicense = "driingLicense",
                birthdate = Date.valueOf("2004-02-02"),
                role = "CUSTOMER"
            )

            val exception = restTemplate.postForEntity("/api/v1/users", invalidUser, String::class.java)

            assertEquals(HttpStatus.BAD_REQUEST, exception.statusCode)
        }

    private fun createTestUser(userId: Long = TEST_USER_ID, username: String = TEST_USERNAME): UserDTO? {
        val createUserDTO = CreateUserDTO(
            id = userId,
            username = username,
            mail = "test@example.com",
            name = "Test User",
            surname = "Test Surname",
            drivingLicense = "drivingLicense",
            birthdate = Date.valueOf(LocalDate.now()),
            role = "CUSTOMER"
        )

        try {
            val user = restTemplate.postForEntity(
                "/api/v1/users",
                createUserDTO,
                String::class.java
            )

            if (user.statusCode == HttpStatus.CREATED) {
                val createdUser = restTemplate.getForEntity(
                    "/api/v1/users/$userId",
                    UserDTO::class.java
                ).body
                return createdUser
            }
        } catch (_: Exception) {
        }
        return null
    }
}