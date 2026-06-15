package org.wa2.reservationservice.integration

import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.annotation.Rollback
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.dtos.MaintenanceRecordDTO
import org.wa2.reservationservice.dtos.VehicleDTO
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.integration.ReservationE2ETest.Companion.TEST_USER_ID
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.MaintenanceRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.PastReservationRepository
import java.text.SimpleDateFormat
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MaintenanceE2ETest : IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var maintenanceRepository: MaintenanceRepository

    @Autowired
    private lateinit var reservationRepository: ActiveReservationRepository

    @Autowired
    private lateinit var pastReservationRepository: PastReservationRepository

    private fun getBaseUrl() = "http://localhost:$port/api/v1"

    private lateinit var testVehicle: VehicleDTO
    private lateinit var testCarModel: CarModelDTO

//    @BeforeEach
//    fun setup() {
////        pastReservationRepository.deleteAll()
////        reservationRepository.deleteAll()
////        maintenanceRepository.deleteAll()
////        vehicleRepository.deleteAll()
////        carModelRepository.deleteAll()
//
//        // Create a car model first
//        testCarModel = createTestCarModel(createSampleCarModelDTO())
//
//        // Then create a vehicle
//        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))
//    }

//    @AfterAll
//    fun cleandb() {
//        pastReservationRepository.deleteAll()
//        vehicleRepository.deleteAll()
//        carModelRepository.deleteAll()
//    }

    @Test
    @Transactional
    @Rollback
    fun `get all maintenance records of a vehicle - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))


        val maintenanceDTO = createSampleMaintenanceDTO()
        val maintenanceId = createTestMaintenance(maintenanceDTO, testVehicle.id).id

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<MaintenanceRecordDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(1, response.body!!.content.size)
        assertEquals(maintenanceDTO.description, response.body!!.content[0].description)
        assertEquals(maintenanceDTO.status, response.body!!.content[0].status)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, maintenanceId)
    }

    @Test
    @Transactional
    @Rollback
    fun `get all maintenance records with filtering by status - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create two maintenance records with different status
        val pendingMaintenance = createSampleMaintenanceDTO(status = Status.PENDING)
        val completedMaintenance = createSampleMaintenanceDTO(status = Status.COMPLETED)

        val pending = createTestMaintenance(pendingMaintenance, testVehicle.id)
        val completed = createTestMaintenance(completedMaintenance, testVehicle.id)

        // Filter by status
        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances?status=PENDING"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<MaintenanceRecordDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(1, response.body!!.content.size)
        assertEquals(Status.PENDING, response.body!!.content[0].status)

        deleteMaintenanceCarModelVehicle(null, null, pending.id)
        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, completed.id)


    }

    @Test
    @Transactional
    @Rollback
    fun `get all maintenance records with filtering by date range - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create two maintenance records with different dates
        val futureDate1 = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 5) }.time
        val futureDate2 = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 10) }.time

        val oldMaintenance = createSampleMaintenanceDTO(scheduledDate = futureDate1)
        val newMaintenance = createSampleMaintenanceDTO(scheduledDate = futureDate2)

        val old = createTestMaintenance(oldMaintenance, testVehicle.id)
        val new = createTestMaintenance(newMaintenance, testVehicle.id)

        // Format dates to yyyy-MM-dd format
        val startDateStr = SimpleDateFormat("yyyy-MM-dd").format(futureDate1)
        val endOfDay = Calendar.getInstance().apply {
            time = futureDate2
            add(Calendar.DAY_OF_MONTH, 1)
        }.time

        val endDateStr = SimpleDateFormat("yyyy-MM-dd").format(endOfDay)
        // Filter by date range
        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances?startingDate=$startDateStr&endingDate=$endDateStr"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<MaintenanceRecordDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(2, response.body!!.content.size)

        deleteMaintenanceCarModelVehicle(null, null, old.id)
        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, new.id)
    }

    @Test
    @Transactional
    @Rollback
    fun `get all maintenance records with sorting - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create two maintenance records with different scheduled dates
        val futureDate1 = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 5) }.time
        val futureDate2 = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 10) }.time

        val oldMaintenance = createSampleMaintenanceDTO(scheduledDate = futureDate1, description = "Old maintenance")
        val newMaintenance = createSampleMaintenanceDTO(scheduledDate = futureDate2, description = "New maintenance")

        val old = createTestMaintenance(oldMaintenance, testVehicle.id)
        val new = createTestMaintenance(newMaintenance, testVehicle.id)

        // Sort by scheduled date in ascending order
        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances?sort=SCHEDULEDMAINTENANCEDATE&order=asc"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<MaintenanceRecordDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(2, response.body!!.content.size)
        // Check if they are sorted correctly
        assertTrue(response.body!!.content[0].scheduledMaintenanceDate.before(response.body!!.content[1].scheduledMaintenanceDate))

        deleteMaintenanceCarModelVehicle(null, null, old.id)
        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, new.id)
    }

    @Test
    @Transactional
    @Rollback
    fun `get all maintenance records with pagination - success`() {
        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val maintenances = mutableListOf<Long>()

        // Create multiple maintenance records
        for (i in 1..5) {
            val maintenance = createSampleMaintenanceDTO(description = "Maintenance $i")
            maintenances.add(createTestMaintenance(maintenance, testVehicle.id).id)
        }

        // Get first page with 2 results
        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances?limit=2&page=0"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<MaintenanceRecordDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(2, response.body!!.content.size)
        assertEquals(5, response.body!!.totalElements)

        for( id in maintenances) {
            deleteMaintenanceCarModelVehicle(null, null, id)
        }
        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)
    }

    @Test
    @Transactional
    @Rollback
    fun `get all maintenance records with invalid pagination - bad request`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances?limit=-1&page=-1"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `get specific maintenance record - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val maintenanceDTO = createSampleMaintenanceDTO()
        val createdMaintenance = createTestMaintenance(maintenanceDTO, testVehicle.id)
        assertNotNull(createdMaintenance)

        val maintenanceId = createdMaintenance.id

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$maintenanceId"

        val response = restTemplate.getForEntity(
            url,
            MaintenanceRecordDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(maintenanceDTO.description, response.body!!.description)
        assertEquals(maintenanceDTO.status, response.body!!.status)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, maintenanceId)

    }

    @Test
    @Transactional
    @Rollback
    fun `get specific maintenance record - not found`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val nonExistentId = 999L

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$nonExistentId"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `create maintenance record - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val maintenanceDTO = createSampleMaintenanceDTO()

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances"

        val response = restTemplate.postForEntity(
            url,
            maintenanceDTO,
            MaintenanceRecordDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body)
        assertEquals(maintenanceDTO.description, response.body!!.description)
        assertEquals(maintenanceDTO.status, response.body!!.status)
        assertTrue(response.body!!.id > 0)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, response.body!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `create maintenance record - bad request with invalid dates`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create a maintenance record with invalid dates (scheduled date before request date)
        val requestDate = Calendar.getInstance().time
        val scheduledDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -5)  // 5 days in the past
        }.time

        val invalidMaintenanceDTO = createSampleMaintenanceDTO(
            requestDate = requestDate,
            scheduledDate = scheduledDate
        )

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances"

        val response = restTemplate.postForEntity(
            url,
            invalidMaintenanceDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertTrue(response.body!!.contains("scheduledMaintenanceDate cannot be past"))

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `create maintenance record - vehicle not found`() {

        val maintenanceDTO = createSampleMaintenanceDTO()
        val nonExistentVehicleId = 999L

        val url = "${getBaseUrl()}/vehicles/$nonExistentVehicleId/maintenances"

        val response = restTemplate.postForEntity(
            url,
            maintenanceDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `update maintenance record - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create a maintenance record first
        val maintenanceDTO = createSampleMaintenanceDTO()
        val createdMaintenance = createTestMaintenance(maintenanceDTO, testVehicle.id)
        assertNotNull(createdMaintenance)
        val maintenanceId = createdMaintenance.id

        // Update with new values
        val updatedMaintenance = maintenanceDTO.copy(
            id = maintenanceId,
            description = "Updated description",
            status = Status.COMPLETED
        )

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$maintenanceId"
        val requestEntity = HttpEntity(updatedMaintenance)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            MaintenanceRecordDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(updatedMaintenance.description, response.body!!.description)
        assertEquals(updatedMaintenance.status, response.body!!.status)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, maintenanceId)

    }

    @Test
    @Transactional
    @Rollback
    fun `update maintenance record - not found`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val nonExistentId = 999L
        val maintenanceDTO = createSampleMaintenanceDTO().copy(id = nonExistentId)

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$nonExistentId"
        val requestEntity = HttpEntity(maintenanceDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `update maintenance record - mismatched IDs`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create a maintenance record first
        val maintenanceDTO = createSampleMaintenanceDTO()
        val createdMaintenance = createTestMaintenance(maintenanceDTO, testVehicle.id)
        assertNotNull(createdMaintenance)
        val maintenanceId = createdMaintenance.id

        // Try to update with mismatched IDs
        val mismatchedUpdate = maintenanceDTO.copy(
            id = maintenanceId + 1  // Different ID
        )

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$maintenanceId"
        val requestEntity = HttpEntity(mismatchedUpdate)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertTrue(response.body!!.contains("ID mismatch"))

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, maintenanceId)

    }

    @Test
    @Transactional
    @Rollback
    fun `delete maintenance record - success`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        // Create a maintenance record first
        val maintenanceDTO = createSampleMaintenanceDTO()
        val createdMaintenance = createTestMaintenance(maintenanceDTO, testVehicle.id)
        assertNotNull(createdMaintenance)

        val maintenanceId = createdMaintenance.id

        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$maintenanceId"

        // Delete the maintenance record
        val deleteResponse = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.OK, deleteResponse.statusCode)

        // Try to get the deleted maintenance record
        val getResponse = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, getResponse.statusCode)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `delete maintenance record - not found`() {

        testCarModel = createTestCarModel(createSampleCarModelDTO())
        testVehicle = createTestVehicle(createSampleVehicleDTO(testCarModel.model))

        val nonExistentId = 999L
        val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$nonExistentId"

        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        deleteMaintenanceCarModelVehicle(testCarModel.id, testVehicle.id, null)
    }

    private fun createSampleCarModelDTO(): CarModelDTO {
        return CarModelDTO(
            model = "Model X",
            brand = "Tesla",
            modelYear = 2022,
            infotainmentOptions = listOf("Navigation", "Bluetooth"),
            safetyFeatures = listOf("ABS", "Airbags"),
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
    }

    private fun createSampleVehicleDTO(carModel: String): VehicleDTO {
        return VehicleDTO(
            id = 0,
            licensePlate = "ABC123",
            carModel = carModel,
            pastDefects = listOf(),
            vin = "ABCQWERTYUIOPASDF",
            availability = "AVAILABLE",
            kilometersTravelled = 100.0,
            pendingCleaning = false,
            pendingRepairs = false,
            minimumScore = 4,
            dailyPrice = 10.0,
        )
    }

    private fun createSampleMaintenanceDTO(
        description: String = "Regular maintenance",
        status: Status = Status.PENDING,
        requestDate: Date = Calendar.getInstance().time,
        scheduledDate: Date = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 5) }.time,
        endDate: Date? = null
    ): MaintenanceRecordDTO {
        return MaintenanceRecordDTO(
            id = 0,
            description = description,
            status = status,
            requestMaintenanceDate = requestDate,
            scheduledMaintenanceDate = scheduledDate,
            endMaintenanceDate = endDate
        )
    }

    private fun createTestCarModel(carModelDTO: CarModelDTO): CarModelDTO {
        val response = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        )

        if (response.statusCode == HttpStatus.CREATED) {
            return response.body!!
        } else {
            throw RuntimeException("Failed to create test car model: ${response.statusCode}")
        }
    }

    private fun createTestVehicle(vehicleDTO: VehicleDTO): VehicleDTO {
        val response = restTemplate.postForEntity(
            "${getBaseUrl()}/vehicles",
            vehicleDTO,
            VehicleDTO::class.java
        )

        if (response.statusCode == HttpStatus.CREATED) {
            return response.body!!
        } else {
            throw RuntimeException("Failed to create test vehicle: ${response.statusCode}")
        }
    }

    private fun createTestMaintenance(maintenanceDTO: MaintenanceRecordDTO, vehicleId: Long): MaintenanceRecordDTO {
        val response = restTemplate.postForEntity(
            "${getBaseUrl()}/vehicles/$vehicleId/maintenances",
            maintenanceDTO,
            MaintenanceRecordDTO::class.java
        )

        if (response.statusCode == HttpStatus.CREATED) {
            return response.body!!
        } else {
            throw RuntimeException("Failed to create test maintenance record: ${response.statusCode}")
        }
    }

    private fun deleteMaintenanceCarModelVehicle(carModelId: Long?, vehicleId: Long?, maintenanceId: Long?) {
        if(maintenanceId != null) {
            val url = "${getBaseUrl()}/vehicles/${testVehicle.id}/maintenances/$maintenanceId"

            // Delete the maintenance record
            val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            assertEquals(HttpStatus.OK, deleteResponse.statusCode)
        }
        if(vehicleId != null) {
            val url = "${getBaseUrl()}/vehicles/${vehicleId}"

            val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            assertEquals(HttpStatus.OK, deleteResponse.statusCode)
        }
        if(carModelId != null) {
            val url = "${getBaseUrl()}/models/${carModelId}"

            val deleteResponse = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
            assertEquals(HttpStatus.OK, deleteResponse.statusCode)
        }
    }
}