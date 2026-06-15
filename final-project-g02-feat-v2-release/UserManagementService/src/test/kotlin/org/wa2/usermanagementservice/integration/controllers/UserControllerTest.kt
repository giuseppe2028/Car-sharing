package org.wa2.usermanagementservice.integration.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional
import org.testcontainers.shaded.org.bouncycastle.asn1.cms.CMSAttributes.contentType
import org.wa2.usermanagementservice.dtos.CreateUserDTO
import org.wa2.usermanagementservice.dtos.ModifyUserDTO
import org.wa2.usermanagementservice.dtos.PatchElegibilityDTO
import org.wa2.usermanagementservice.enums.Role
import org.wa2.usermanagementservice.integration.IntegrationTest
import org.wa2.usermanagementservice.repositories.UserRepository
import java.sql.Date

@AutoConfigureMockMvc
class UserControllerTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private val baseUrl = "/api/v1"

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

    @BeforeEach
    fun cleanBefore() {
        userRepository.deleteAll()
    }


    @AfterEach
    fun cleanAfter() {
        userRepository.deleteAll()
    }

    fun createUserCustomer(): CreateUserDTO? {
        val result = mockMvc.post("$baseUrl/users") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createUserDTOCustomer)
        }.andExpect {
            status { isCreated() }
        }

        val responseContent = result.andReturn().response.contentAsString
        return objectMapper.readValue(responseContent, CreateUserDTO::class.java)
    }

    fun deleteUserCustomer(userId: Long) {
        mockMvc.delete("$baseUrl/users/$userId").andExpect {
            status { isOk() }
        }
    }

    @Test
    fun `get user by id`() {

        val id = createUserCustomer()?.id

        mockMvc.get("$baseUrl/users/$id") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content {jsonPath("username").value("user")}
            content {jsonPath("mail").value("mail-user@gmail.com")
            }
        }
        deleteUserCustomer(id?: 1)
    }

    @Test
    fun `get user by username`() {
        val user = createUserCustomer()
        val username = user?.username

        mockMvc.get("$baseUrl/users/username/$username") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("username").value("user")
            jsonPath("mail").value("mail-user@gmail.com")
        }
        deleteUserCustomer(user?.id ?: 1)
    }

    @Test
    fun `create a new user`() {
        val result = mockMvc.post("$baseUrl/users") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createUserDTOCustomer)
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("username").value("user")
            jsonPath("mail").value("mail-user@gmail.com")
        }

        val responseContent = result.andReturn().response.contentAsString
        val user = objectMapper.readValue(responseContent, CreateUserDTO::class.java)

        deleteUserCustomer(user.id ?: 1)
    }

    @Test
    fun `update user with put`() {
        val createdUser = createUserCustomer()

        val updatedDTO = ModifyUserDTO(
            id = createdUser?.id ?: 1,
            username = "modifiedUser",
            mail = "modifiedUser@gmail.com",
            drivingLicense = "modifiedDrivingLicense",
            birthdate = Date.valueOf("1995-05-05")
        )

        mockMvc.put("$baseUrl/users/${createdUser?.id}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updatedDTO)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("username").value("modifiedUser")
            jsonPath("mail").value("modifiedUser@gmail.com")
            jsonPath("drivingLicense").value("modifiedDrivingLicense")
            jsonPath("birthdate").value(Date.valueOf("1995-05-05"))
        }
        deleteUserCustomer(createdUser?.id ?: 1)
    }

    @Test
    fun `patch user eligibility`() {
        val createdUser = createUserCustomer()

        val patchDTO = PatchElegibilityDTO(
            userId = createdUser?.id ?: 1,
            reliabilityScore = 4,
            numRentals = 4
        )

        mockMvc.patch("$baseUrl/users/${createdUser?.id}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(patchDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("reliabilityScore").value(4)
            jsonPath("numRentals").value(4)
        }
        deleteUserCustomer(createdUser?.id ?: 1)
    }


    @Test
    fun `delete user`() {
        val createdUser = createUserCustomer()

        mockMvc.delete("$baseUrl/users/${createdUser?.id}").andExpect {
            status { isOk() }
        }

        mockMvc.get("$baseUrl/users/${createdUser?.id}").andExpect{
            status().isNotFound
        }
    }

    @Test
    fun `get eligibility of a customer`() {
        val createdUser = createUserCustomer()

        mockMvc.get("$baseUrl/customers/${createdUser?.id}/eligibility")
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("userId").value(createdUser?.id)
                jsonPath("reliabilityScore").value(0) //appena creato avrà entrambi a 0 di default
                jsonPath("numRentals").value(0)
            }
        deleteUserCustomer(createdUser?.id ?: 1)
    }



}