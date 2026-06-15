package org.wa2.reservationservice.integration

import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.mockito.ArgumentMatchers.*
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.TestPropertySource
import org.springframework.web.client.HttpClientErrorException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.networkData.CreateOrderBody
import org.wa2.reservationservice.networkData.UserElegibilityResponse
import org.wa2.reservationservice.networkData.UserResponse
import org.wa2.reservationservice.repositories.*
import org.wa2.reservationservice.services.PaymentServiceClientAdapter
import org.wa2.reservationservice.services.UserServiceClientAdapter
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = ["SKIP_PAYMENT_CALL=true"])
class ReservationE2ETest: IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @MockBean
    lateinit var userServiceClientAdapter: UserServiceClientAdapter

//    @MockBean
//    lateinit var paymentServiceClientAdapter: PaymentServiceClientAdapter

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var activeReservationRepository: ActiveReservationRepository

    @Autowired
    private lateinit var noteRepository: NoteRepository

    @Autowired
    private lateinit var pastReservationRepository: PastReservationRepository

    private fun getBaseUrl() = "http://localhost:$port/api/v1"

    companion object {
        const val TEST_USER_ID = 1L
    }

    @BeforeEach
    fun setup() {

        `when`(userServiceClientAdapter.getUserById(1L)).thenReturn(
            UserResponse(
                id = 1L,
                name = "Mario Rossi",
                mail = "MarioRossi@mail.com",
                reliabilityScore = 3,
                username = "Mario123",
                surname = "Rossi",
                drivingLicense = "AB123",
                birthdate = java.sql.Date.valueOf("1998-11-23"),
                role = "CUSTOMER",
                numRentals = 2
            )
        )

        `when`(userServiceClientAdapter.getUserByUsername("Mario123")).thenReturn(
            UserResponse(
                id = 1L,
                name = "Mario Rossi",
                mail = "MarioRossi@mail.com",
                reliabilityScore = 3,
                username = "Mario123",
                surname = "Rossi",
                drivingLicense = "AB123",
                birthdate = java.sql.Date.valueOf("1998-11-23"),
                role = "CUSTOMER",
                numRentals = 2
            )
        )

        `when`(userServiceClientAdapter.getEligibility(1L)).thenReturn(
            UserElegibilityResponse(
                id = 1L,
                reliabilityScore = 5,
                numRentals = 1
            )
        )
    }

    @AfterEach
    fun cleandb() {
        activeReservationRepository.deleteAll()
        pastReservationRepository.deleteAll()
        noteRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }

    @Test
    @Transactional
    @Rollback
    fun `get current reservations - success`() {
        // Create test data: car model, vehicle, and reservation
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle?.id ?: 1L

        val startDate = Date(System.currentTimeMillis() + 3600000) // One hour in the future
        val endDate = Date(System.currentTimeMillis() + 86400000)  // One day in the future
//        doAnswer {
//            println("createOrder chiamato con: ${it.arguments[0]}")
//            "paypal-url"
//        }.whenever(paymentServiceClientAdapter).createOrder(any(CreateOrderBody::class.java))


        // Create a reservation
        val reservationDTO = CreateReservationDTO(
            userId = TEST_USER_ID,
            vehicleId = vehicleId,
            startDate = startDate,
            scheduledEndDate = endDate,
            pickupAddress = "Test Start Address",
            pickoffAddress = "Test End Address",
            totalAmount = 100.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456",
        )

        val reservation = createTestReservation(reservationDTO)

        // Test the endpoint
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetCurrentReservationsDTO>>() {}
        )

        println("RESERVATION: ${reservation}")

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertTrue(response.body!!.content.isNotEmpty())
        assertEquals(TEST_USER_ID, response.body!!.content[0].userId)
        assertEquals(vehicleId, response.body!!.content[0].vehicleId)

        deleteReservationCarModelVehicle(carModel.id, vehicleId, reservation?.id, null)
    }

    @Test
    @Transactional
    @Rollback
    fun `get specific current reservation - success`() {
        // Create test data
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle?.id ?: 1L

        val startDate = Date(System.currentTimeMillis() + 3600000) // One hour in the future
        val endDate = Date(System.currentTimeMillis() + 86400000)  // One day in the future

        val reservationDTO = CreateReservationDTO(
            userId = TEST_USER_ID,
            vehicleId = vehicleId,
            startDate = startDate,
            scheduledEndDate = endDate,
            pickupAddress = "Test Start Address",
            pickoffAddress = "Test End Address",
            totalAmount = 100.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val reservation = createTestReservation(reservationDTO)
        val reservationId = reservation?.id ?: 1L

        // Test the endpoint
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}"

        val response = restTemplate.getForEntity(
            url,
            GetCurrentReservationDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(TEST_USER_ID, response.body!!.userId)
        assertEquals(vehicleId, response.body!!.vehicleId)
        assertEquals(reservationId, response.body!!.id)

        deleteReservationCarModelVehicle(carModel.id, vehicleId, reservation?.id, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `get specific current reservation - not found`() {
        val nonExistentReservationId = 999L
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${nonExistentReservationId}"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }


//    @Test
//    @Transactional
//    @Rollback
//    fun `delete current reservation - success`() {
//        // Create test data
//        val carModel = createTestCarModel()
//        val vehicle = createTestVehicle(carModel.model)
//        val vehicleId = vehicle?.id ?: 1L
//
//        val startDate = Date(System.currentTimeMillis() + 3600000) // One hour in the future
//        val endDate = Date(System.currentTimeMillis() + 86400000)  // One day in the future
//
//        val reservationDTO = CreateReservationDTO(
//            userId = TEST_USER_ID,
//            vehicleId = vehicleId,
//            startDate = startDate,
//            scheduledEndDate = endDate,
//            pickupAddress = "Test Start Address",
//            pickoffAddress = "Test End Address",
//        )
//
//
//        val reservation = createTestReservation(reservationDTO)
//        val reservationId = reservation?.id ?: 1L
//
//        // Test the endpoint
//        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}"
//
//        val deleteResponse = restTemplate.exchange(
//            url,
//            HttpMethod.DELETE,
//            null,
//            String::class.java
//        )
//
//        assertEquals(HttpStatus.OK, deleteResponse.statusCode)
//
//        // Verify the reservation is deleted
//        val getResponse = restTemplate.getForEntity(
//            url,
//            String::class.java
//        )
//
//        assertEquals(HttpStatus.NOT_FOUND, getResponse.statusCode)
//
//        deleteReservationCarModelVehicle(carModel.id, vehicleId, null, null)
//
//    }

    @Test
    @Transactional
    @Rollback
    fun `delete current reservation - not found`() {
        val nonExistentReservationId = 999L
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${nonExistentReservationId}"

        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `checkout current reservation - success`() {
        // Create test data
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle!!.id

        val startDate = Date(System.currentTimeMillis() + 3600000) // One hour in the future
        val endDate = Date(System.currentTimeMillis() + 86400000)  // One day in the future

        val reservationDTO = CreateReservationDTO(
            userId = TEST_USER_ID,
            vehicleId = vehicleId,
            startDate = startDate,
            scheduledEndDate = endDate,
            pickupAddress = "Test Start Address",
            pickoffAddress = "Test End Address",
            totalAmount = 100.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val reservation = createTestReservation(reservationDTO)
        val reservationId = reservation?.id ?: 0L

        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}/checkout"

        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "Test checkout"
        )

        val requestEntity = HttpEntity(modifyReservationDTO)
            val response = restTemplate.exchange(
                url,
                HttpMethod.PATCH,
                requestEntity,
                GetPastReservationDTO::class.java
            )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)
            assertEquals(TEST_USER_ID, response.body!!.userId)
            assertEquals(4, response.body!!.vehicleEvaluation)
            assertEquals("Test checkout", response.body!!.evaluationDescription)

            deleteReservationCarModelVehicle(carModel.id, vehicleId, null, response.body!!.id)

    }


    @Test
    @Transactional
    @Rollback
    fun `checkout current reservation - reservation not found`() {
        val nonExistentReservationId = 999L
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${nonExistentReservationId}/checkout"

        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "Test checkout"
        )

        val requestEntity = HttpEntity(modifyReservationDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PATCH,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `get past specific reservation - success`() {
        // Create test data
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle?.id ?: 1L

        val startDate = Date(System.currentTimeMillis() + 3600000) // One hour in the future
        val endDate = Date(System.currentTimeMillis() + 86400000)  // One day in the future

        val reservationDTO = CreateReservationDTO(
            userId = TEST_USER_ID,
            vehicleId = vehicleId,
            startDate = startDate,
            scheduledEndDate = endDate,
            pickupAddress = "Test Start Address",
            pickoffAddress = "Test End Address",
            totalAmount = 100.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val reservation = createTestReservation(reservationDTO)
        val reservationId = reservation?.id ?: 1L


        // Check out the reservation to make it a past reservation
        val checkoutUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}/checkout"
        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "Test checkout"
        )

        val pastReservation = restTemplate.exchange(
            checkoutUrl,
            HttpMethod.PATCH,
            HttpEntity(modifyReservationDTO),
            GetPastReservationDTO::class.java
        ).body!!

        // Test getting the past reservation
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past/${pastReservation.id}"

        val response = restTemplate.getForEntity(
            url,
            GetPastReservationDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(TEST_USER_ID, response.body!!.userId)
        assertEquals(4, response.body!!.vehicleEvaluation)
        assertEquals("Test checkout", response.body!!.evaluationDescription)

        deleteReservationCarModelVehicle(carModel.id, vehicleId, null, pastReservation.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `get past specific reservation - not found`() {
        val nonExistentReservationId = 999L
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past/${nonExistentReservationId}"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `get all past reservations - success`() {
        // Create test data
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle?.id ?: 1L

        val pastIds = mutableListOf<Long>()

        // Create and checkout multiple reservations
        for (i in 1..3) {

            val startDate = Date(System.currentTimeMillis() + (i * 2 * 86400000)) // i*3 days ago
            val endDate = Date(System.currentTimeMillis() + (i * 3 * 86400000))   // i*2 days ago

            val reservationDTO = CreateReservationDTO(
                userId = TEST_USER_ID,
                vehicleId = vehicleId,
                startDate = startDate,
                scheduledEndDate = endDate,
                pickupAddress = "Start Address $i",
                pickoffAddress = "End Address $i",
                totalAmount = 100.0,
                billingAddress = "via roma 2",
                country = "IT",
                zipCode = "5456"
            )


            val reservation = createTestReservation(reservationDTO)
            val reservationId = reservation?.id ?: 1L

            // Checkout the reservation
            val checkoutUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}/checkout"
            val modifyReservationDTO = ModifyCurrentReservationDTO(
                vehicleEvaluation = 4,
                vehicleEvaluationDescription = "Test checkout"
            )

            val id = restTemplate.exchange(
                checkoutUrl,
                HttpMethod.PATCH,
                HttpEntity(modifyReservationDTO),
                GetPastReservationDTO::class.java
            ).body!!.id

            pastIds.add(id)
        }

        // Test getting all past reservations
        val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetPastReservationsDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(3, response.body!!.content.size)

        for(id in pastIds) {
            deleteReservationCarModelVehicle(null, null, null, id)
        }

        deleteReservationCarModelVehicle(carModel.id, vehicleId, null, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `get all past reservations with filtering - success`() {
        // Create test data
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle?.id ?: 1L

        // Create specific past reservations for filtering
        val specificStartAddress = "FilterStartAddress"
        val specificEndAddress = "FilterEndAddress"

        // Create reservation with specific addresses
        val startDate = Date(System.currentTimeMillis() + 3600000) // One hour in the future
        val endDate = Date(System.currentTimeMillis() + 86400000)  // One day in the future


        val reservationDTO = CreateReservationDTO(
            userId = TEST_USER_ID,
            vehicleId = vehicleId,
            startDate = startDate,
            scheduledEndDate = endDate,
            pickupAddress = specificStartAddress,
            pickoffAddress = specificEndAddress,
            totalAmount = 100.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456",
        )

        val reservation = createTestReservation(reservationDTO)
        val reservationId = reservation?.id ?: 1L

        // Checkout the reservation
        val checkoutUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}/checkout"
        val modifyReservationDTO = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "Test checkout"
        )
        val pastReservationId1 = restTemplate.exchange(
            checkoutUrl,
            HttpMethod.PATCH,
            HttpEntity(modifyReservationDTO),
            GetPastReservationDTO::class.java
        ).body!!.id

        val startDate2 = Date(System.currentTimeMillis() + (5 * 86400000)) // 5 days ago
        val endDate2 = Date(System.currentTimeMillis() + (6 * 86400000))   // 4 days ago

        // Create another reservation with different addresses
        val otherReservationDTO = CreateReservationDTO(
            userId = TEST_USER_ID,
            vehicleId = vehicleId,
            startDate = startDate2,
            scheduledEndDate = endDate2,
            pickupAddress = "DifferentStartAddress",
            pickoffAddress = "DifferentEndAddress",
            totalAmount = 100.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        val otherReservation = createTestReservation(otherReservationDTO)
        val otherReservationId = otherReservation?.id ?: 2L

        // Checkout the other reservation
        val otherCheckoutUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${otherReservationId}/checkout"
        val pastReservationId2 =restTemplate.exchange(
            otherCheckoutUrl,
            HttpMethod.PATCH,
            HttpEntity(modifyReservationDTO),
            GetPastReservationDTO::class.java
        ).body!!.id

        // Test filtering by start address
        val startAddressUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past?startAddress=${specificStartAddress}"

        val startAddressResponse = restTemplate.exchange(
            startAddressUrl,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetPastReservationsDTO>>() {}
        )

        assertEquals(HttpStatus.OK, startAddressResponse.statusCode)
        assertNotNull(startAddressResponse.body)
        assertEquals(1, startAddressResponse.body!!.content.size)
        assertEquals(specificStartAddress, startAddressResponse.body!!.content[0].pickupAddress)

        // Test filtering by end address
        val endAddressUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past?endAddress=${specificEndAddress}"

        val endAddressResponse = restTemplate.exchange(
            endAddressUrl,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetPastReservationsDTO>>() {}
        )

        assertEquals(HttpStatus.OK, endAddressResponse.statusCode)
        assertNotNull(endAddressResponse.body)
        assertEquals(1, endAddressResponse.body!!.content.size)
        assertEquals(specificEndAddress, endAddressResponse.body!!.content[0].pickoffAddress)

        deleteReservationCarModelVehicle(null, null, null, pastReservationId1)
        deleteReservationCarModelVehicle(carModel.id, vehicleId, null, pastReservationId2)

    }

    @Test
    @Transactional
    @Rollback
    fun `get all past reservations with sorting - success`() {

        // Create test data
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle(carModel.model)
        val vehicleId = vehicle?.id ?: 1L

        val pastIds = mutableListOf<Long>()

        // Create multiple reservations with different properties for sorting
        for (i in 1..3) {
            val startDate = Date(System.currentTimeMillis() + (i * 2 * 86400000)) // i*3 days ago
            val endDate = Date(System.currentTimeMillis() + (i * 3 * 86400000))   // i*2 days ago

            val reservationDTO = CreateReservationDTO(
                userId = TEST_USER_ID,
                vehicleId = vehicleId,
                startDate = startDate,
                scheduledEndDate = endDate,
                pickupAddress = "Start Address $i",
                pickoffAddress = "End Address $i",
                totalAmount = 100.0,
                billingAddress = "via roma 2",
                country = "IT",
                zipCode = "5456"
            )

            val reservation = createTestReservation(reservationDTO)
            val reservationId = reservation?.id ?: i.toLong()

            // Checkout the reservation with different kilometers
            val checkoutUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}/checkout"
            val modifyReservationDTO = ModifyCurrentReservationDTO(
                vehicleEvaluation = 4,
                vehicleEvaluationDescription = "Test checkout"
            )
            val id = restTemplate.exchange(
                checkoutUrl,
                HttpMethod.PATCH,
                HttpEntity(modifyReservationDTO),
                GetPastReservationDTO::class.java
            ).body!!.id
            pastIds.add(id)
        }

        // Test sorting by start date in descending order
        val sortUrl = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past?sort=STARTDATE&order=desc"

        val sortResponse = restTemplate.exchange(
            sortUrl,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetPastReservationsDTO>>() {}
        )

        assertEquals(HttpStatus.OK, sortResponse.statusCode)
        assertNotNull(sortResponse.body)
        assertEquals(3, sortResponse.body!!.content.size)

        // Verify sorting: the first item should have the most recent start date (which is the reservation with i=1)
        val firstItem = sortResponse.body!!.content[0]
        val lastItem = sortResponse.body!!.content[2]

        // The first item should be newer than the last item
        assertTrue(firstItem.startDate.after(lastItem.startDate))

        for(id in pastIds) {
            deleteReservationCarModelVehicle(null, null, null, id)

        }
        deleteReservationCarModelVehicle(carModel.id, vehicleId, null, null)
    }

    // Helper methods to create test data
    private fun createTestCarModel(): CarModelDTO {
        val createCarModelDTO = CarModelDTO(
            model = "Tesla Model S",
            brand = "Tesla",
            modelYear = 2023,
            infotainmentOptions = emptyList(),
            safetyFeatures = emptyList(),
            id = 0,
            displacement = 100.0,
            transmission = "AUTOMATIC",
            dailyPrice = 150.0,
            drivetrain = "AWD",
            engineType = "ELECTRIC",
            seats = 5,
            doors = 4,
            segment = "Luxury",
            category = "Sedan",
            airConditioning = true,
            luggageCapacity = 28
        )

        val response = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            createCarModelDTO,
            CarModelDTO::class.java
        )

        println("ERRORE CAR MODEL: $response")

        assertEquals(HttpStatus.CREATED, response.statusCode)
        return response.body!!
    }

    private fun createTestVehicle(carModel: String): VehicleDTO? {
        val vehicleDTO = CreateVehicleDTO(
            carModel = carModel,
            licensePlate = "ABC123XYZ",
            vin = "VIN123456789ABCDE",
            availability = "AVAILABLE",
            minimumScore = 3,
            pastDefects = emptyList(),
            kilometersTravelled = 5000.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        val response = restTemplate.postForEntity(
            "${getBaseUrl()}/vehicles",
            vehicleDTO,
            VehicleDTO::class.java
        )

        println("ERRORE VEHICLE: $response")

        return if (response.statusCode == HttpStatus.CREATED) response.body else null
    }

    private fun createTestReservation(reservationDTO: CreateReservationDTO): GetCurrentReservationDTO? {
        return try {
            println("AAA")
            val response = restTemplate.postForEntity(
                "${getBaseUrl()}/vehicles/${reservationDTO.vehicleId}/reservations",
                reservationDTO,
                InsertedReservationResponseDTO::class.java
            )
            println("ERRORE RESERVATION: $response")
            if (response.statusCode == HttpStatus.CREATED) response.body?.reservation else null
        } catch (ex: HttpClientErrorException) {
            println("Status Code: ${ex.statusCode}")
            println("Response Body: ${ex.responseBodyAsString}")
            println("Headers: ${ex.responseHeaders}")
            throw ex // opzionale, rilancia l'eccezione se vuoi far fallire il test
        }
    }

    private fun deleteReservationCarModelVehicle(carModelId: Long?, vehicleId: Long?, reservationId: Long?, pastReservationId: Long?) {
        if(pastReservationId != null) {
            val url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past/${pastReservationId}"

            val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            println("ERRORE QUI PAST RESERVATION1 $deleteResponse")
        }
        if(reservationId != null) {
            var url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/current/${reservationId}/checkout"

            val modifyReservationDTO = ModifyCurrentReservationDTO(
                vehicleEvaluation = 4,
                vehicleEvaluationDescription = "Test checkout"
            )

            val requestEntity = HttpEntity(modifyReservationDTO)

            val response = restTemplate.exchange(
                url,
                HttpMethod.PATCH,
                requestEntity,
                GetPastReservationDTO::class.java
            )
            println("ERRORE QUI RESERVATION $response")

             url = "${getBaseUrl()}/users/$TEST_USER_ID/reservations/past/${response.body!!.id}"

             val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            println("ERRORE QUI PAST RESERVATION2 $deleteResponse")
        }
        if(vehicleId != null) {
            val url = "${getBaseUrl()}/vehicles/${vehicleId}"

            val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            println("ERRORE QUI VEICOLO $deleteResponse")

        }
        if(carModelId != null) {
            val url = "${getBaseUrl()}/models/${carModelId}"

            val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            println("ERRORE QUI CAR MODEL $deleteResponse")

        }
    }
}