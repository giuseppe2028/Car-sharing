package org.wa2.reservationservice.integration.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import junit.framework.TestCase.assertTrue
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.dtos.CreateVehicleDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.dtos.VehicleDTO
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.networkData.CreateOrderBody
import org.wa2.reservationservice.networkData.UserElegibilityResponse
import org.wa2.reservationservice.networkData.UserResponse
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.PastReservationRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.CarModelServiceImpl
import org.wa2.reservationservice.services.PaymentServiceClientAdapter
import org.wa2.reservationservice.services.UserServiceClientAdapter
import org.wa2.reservationservice.utils.ReservationSortField
import java.sql.Date
import java.text.SimpleDateFormat
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = ["SKIP_PAYMENT_CALL=true"])
class ReservationControllerTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    private val logger = LoggerFactory.getLogger(ReservationControllerTest::class.java)

    @MockBean
    lateinit var userServiceClientAdapter: UserServiceClientAdapter

//    @MockBean
//    lateinit var paymentServiceClientAdapter: PaymentServiceClientAdapter

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var activeReservationRepository: ActiveReservationRepository

    @Autowired
    private lateinit var pastReservationRepository: PastReservationRepository

    private val baseUrl = "/api/v1"
    private val userId = 1L
    private val userReservationsUrl = "$baseUrl/users/$userId/reservations"
    private lateinit var testCarModel: CarModelDTO
    private lateinit var testVehicle: VehicleDTO
    private var testReservationId: Long = 1

    @BeforeEach
    fun setup() {
        // Clear all repositories
        pastReservationRepository.deleteAll()
        activeReservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()

        `when`(userServiceClientAdapter.getUserById(1L)).thenReturn(
            UserResponse(
                id = 1L,
                name = "Mario Rossi",
                mail = "MarioRossi@mail.com",
                reliabilityScore = 3,
                username = "Mario123",
                surname = "Rossi",
                drivingLicense = "AB123",
                birthdate = Date.valueOf("1998-11-23"),
                role = "CUSTOMER",
                numRentals = 2
            )
        )

        `when`(userServiceClientAdapter.getUserById(1L)).thenReturn(
            UserResponse(
                id = 1L,
                name = "Mario Rossi",
                mail = "MarioRossi@mail.com",
                reliabilityScore = 3,
                username = "Mario123",
                surname = "Rossi",
                drivingLicense = "AB123",
                birthdate = Date.valueOf("1998-11-23"),
                role = "CUSTOMER",
                numRentals = 2
            )
        )

        `when`(userServiceClientAdapter.getEligibility(1L)).thenReturn(
            UserElegibilityResponse(
                id = userId,
                reliabilityScore = 5,
                numRentals = 1
            )
        )
        // Create test car model and vehicle
        testCarModel = createCarModel()
        testVehicle = createVehicle(
            CreateVehicleDTO(
                carModel = testCarModel.model,
                licensePlate = "TEST123",
                vin = "12345678901234567",
                availability = "AVAILABLE",
                kilometersTravelled = 1000.1,
                pendingCleaning = false,
                pendingRepairs = true,
                pastDefects = listOf(),
                minimumScore = 2
            )
        )

        val startDate = java.util.Date(System.currentTimeMillis() + 3600000) // One hour in the future
        val endDate = java.util.Date(System.currentTimeMillis() + 86400000)  // One day in the future

        // Create a test reservation for the user
        val createReservationDTO = CreateReservationDTO(
            startDate = startDate,
            scheduledEndDate = endDate,
            pickupAddress = "Start Street 123",
            pickoffAddress = "End Avenue 456",
            userId = 1,
            vehicleId = testVehicle.id,
            totalAmount = 10.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        // Create a reservation via the vehicle endpoint
        val result = mockMvc.post("$baseUrl/vehicles/${testVehicle.id}/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createReservationDTO)
        }.andExpect {
            status { isCreated() }
        }

        val createdReservation = objectMapper.readValue(result.andReturn().response.contentAsString, InsertedReservationResponseDTO::class.java)!!.reservation
        logger.info("AAA: ${createdReservation.id}")
        testReservationId = createdReservation.id
    }


    private fun getSimpleDateFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd")
    }

    fun createCarModel(): CarModelDTO {
        val createCarModelDTO = CarModelDTO(
            model = "Model X",
            brand = "Tesla",
            modelYear = 2022,
            infotainmentOptions = emptyList(),
            safetyFeatures = emptyList(),
            id = 0,
            displacement = 100.0,
            transmission = "AUTOMATIC",
            dailyPrice = 100.0,
            drivetrain = "AWD",
            engineType = "ELECTRIC",
            seats = 5,
            doors = 4,
            segment = "Luxury",
            category = "SUV",
            airConditioning = true,
            luggageCapacity = 5
        )

        val result = mockMvc.post("$baseUrl/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createCarModelDTO)
        }.andExpect {
            status { isCreated() }
        }

        return objectMapper.readValue(result.andReturn().response.contentAsString, CarModelDTO::class.java)
    }

    fun createVehicle(vehicleDTO: CreateVehicleDTO): VehicleDTO {
        val result = mockMvc.post("$baseUrl/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicleDTO)
        }.andExpect {
            status { isCreated() }
        }

        return objectMapper.readValue(result.andReturn().response.contentAsString, VehicleDTO::class.java)
    }

    @Test
    fun `test get current reservations returns 200 OK`() {
        mockMvc.get("$userReservationsUrl/current") {
            param("limit", "10")
            param("page", "0")
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content").isArray()
            jsonPath("$.totalElements").isNumber()
        }
    }

    @Test
    fun `test get current reservations returns 400 Bad Request with invalid parameters`() {
        mockMvc.get("$userReservationsUrl/current") {
            param("limit", "-1")
            param("page", "0")
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `test get specific current reservation returns 200 OK`() {
        mockMvc.get("$userReservationsUrl/current/$testReservationId").andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id").value(testReservationId)
        }
    }

    @Test
    fun `test get specific current reservation returns 404 Not Found for non-existent reservation`() {
        val nonExistentId = 9999L
        mockMvc.get("$userReservationsUrl/current/$nonExistentId").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `test delete current reservation returns 200 OK`() {
        mockMvc.delete("$userReservationsUrl/current/$testReservationId").andExpect {
            status { isOk() }
        }

        // Verify the reservation is deleted
        mockMvc.get("$userReservationsUrl/current/$testReservationId").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `test delete current reservation returns 404 Not Found for non-existent reservation`() {
        val nonExistentId = 9999L
        mockMvc.delete("$userReservationsUrl/current/$nonExistentId").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `test patch current reservation returns 404 Not Found for non-existent reservation`() {
        val nonExistentId = 9999L
        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "All good with the vehicle"
        )

        mockMvc.patch("$userReservationsUrl/current/$nonExistentId/checkout") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifyReservationDTO)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `test get past specific reservation returns 200 OK after checkout`() {
        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "All good with the vehicle"
        )

        val result = mockMvc.patch("$userReservationsUrl/current/$testReservationId/checkout") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifyReservationDTO)
        }.andExpect {
            status { isOk() }
        }

        val pastReservation = objectMapper.readValue(result.andReturn().response.contentAsString, GetPastReservationDTO::class.java)
        val reservationId = pastReservation.id
        logger.info("ciao $userReservationsUrl/past/$reservationId")
        // Then verify we can retrieve it as a past reservation
        mockMvc.get("$baseUrl/users/1/reservations/past/$reservationId").andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id").value(testReservationId)
        }
    }

    @Test
    fun `test get past specific reservation returns 404 Not Found for non-existent reservation`() {
        val nonExistentId = 9999L
        mockMvc.get("$userReservationsUrl/past/$nonExistentId").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `test get past reservations returns 200 OK after checkout`() {
        // First, checkout the reservation
        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "All good with the vehicle"
        )

        mockMvc.patch("$userReservationsUrl/current/$testReservationId/checkout") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifyReservationDTO)
        }

        // Then retrieve past reservations
        mockMvc.get("$userReservationsUrl/past") {
            param("limit", "10")
            param("page", "0")
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content").isArray()
            jsonPath("$.totalElements").isNumber()
            jsonPath("$.totalElements").value(1)
        }
    }

    @Test
    fun `test get past reservations with filtering parameters returns 200 OK`() {
        // First, checkout the reservation
        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "All good with the vehicle"
        )

        mockMvc.patch("$userReservationsUrl/current/$testReservationId/checkout") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifyReservationDTO)
        }

        val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME
        val startDate = ZonedDateTime.now().plusHours(1)
        val endDate = ZonedDateTime.now().plusDays(1)

        val formattedStartDate = startDate.format(formatter)
        val formattedEndDate = endDate.format(formatter)

        // Then retrieve past reservations with filters
        mockMvc.get("$userReservationsUrl/past") {
            param("limit", "10")
            param("page", "0")
            param("startingDate", formattedStartDate)
            param("endingDate", formattedEndDate )
            param("startAddress", "Start")
            param("endAddress", "End")
            param("sort", ReservationSortField.STARTDATE.toString())
            param("order", "desc")
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content").isArray()
        }
    }

    @Test
    fun `test get past reservations returns 400 Bad Request with invalid parameters`() {
        mockMvc.get("$userReservationsUrl/past") {
            param("limit", "-1")
            param("page", "0")
        }.andExpect {
            status { isBadRequest() }
        }
    }
}