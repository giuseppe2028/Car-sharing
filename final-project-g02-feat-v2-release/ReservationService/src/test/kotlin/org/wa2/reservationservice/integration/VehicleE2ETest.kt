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
import org.springframework.test.context.TestExecutionListeners
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class VehicleE2ETest : IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var vehicleRepository: VehicleRepository

    @Autowired
    lateinit var carModelRepository: CarModelRepository

    @Autowired
    lateinit var reservationRepository: ActiveReservationRepository

    private fun getBaseUrl() = "http://localhost:$port/api/v1"

    @AfterAll
    fun cleandb() {
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }


    @Test
    @Transactional
    @Rollback
    fun `get all vehicles - success`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjz",
            vin = "VIN1234567890aaaz",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = vehicle?.id ?: 1L

        val url = "${getBaseUrl()}/vehicles"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<AllVehicleDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(vehicleDTO.licensePlate, response.body!!.content[0].licensePlate)
        assertEquals(vehicleDTO.vin, response.body!!.content[0].vin)
    }

    @Test
    @Transactional
    @Rollback
    fun `get single vehicle - success`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjz",
            vin = "VIN1234567890aaaz",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = vehicle?.id ?: 1L


        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

        val response = restTemplate.getForEntity(
            url,
            VehicleDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(vehicleDTO.licensePlate, response.body!!.licensePlate)
        assertEquals(vehicleDTO.vin, response.body!!.vin)
    }

    @Test
    @Transactional
    @Rollback
    fun `get single vehicle - vehicleNotFound`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = 99L

        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }



    @Test
    @Transactional
    @Rollback
    fun `insert vehicle - success`() {
        val createCarModelDTO = CarModelDTO(
            model = "Model X1",
            brand = "Tesla1",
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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "agdfghjklasdfghj1",
            vin = "VIk1234567890aaa1",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)

        val url = "${getBaseUrl()}/vehicles"

        val response = restTemplate.postForEntity(
            url,
            vehicleDTO,
            VehicleDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertEquals(vehicleDTO.vin, response.body!!.vin)
        assertEquals(vehicleDTO.licensePlate, response.body!!.licensePlate)
    }

    @Test
    @Transactional
    @Rollback
    fun `insert vehicle- Bad Request`() {

        val createCarModelDTO = CarModelDTO(
            model = "Model X2",
            brand = "Tesla2",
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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)


        val url = "${getBaseUrl()}/vehicles"

        val response = restTemplate.postForEntity(
            url,
            vehicleDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `insert vehicle - CarModel Not found`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model+"Notexists",
            licensePlate = "asdfghjklasdfgxjx",
            vin = "VIN1234567890acaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)

        val url = "${getBaseUrl()}/vehicles"

        val response = restTemplate.postForEntity(
            url,
            vehicleDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertTrue { response.body!!.contains("Error: CarModel not found") }
    }

    @Test
    @Transactional
    @Rollback
    fun `insert vehicle - Conflict`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        val carModel = createTestCarModel(createCarModelDTO)

        val url = "${getBaseUrl()}/vehicles"

       restTemplate.postForEntity(
            url,
            vehicleDTO,
            String::class.java
        )

        val response = restTemplate.postForEntity(
            url,
            vehicleDTO,
            String::class.java
        )

        assertEquals(HttpStatus.CONFLICT, response.statusCode)
        assertTrue {
            response.body!!.contains("already exists")
        }
    }


    @Test
    @Transactional
    @Rollback
    fun `modify vehicle - success`() {

        val createCarModelDTO = CarModelDTO(
            model = "Model X2",
            brand = "Tesla2",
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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghj2",
            vin = "VIN1234567890aaab",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        println("VEICOLO: $vehicle")
        val vehicleId = vehicle?.id ?: 1L

        val modifyVehicleDTO = ModifyVehicleDTO(
            id = vehicleId,
            carModel = vehicleDTO.carModel,
            licensePlate = vehicleDTO.licensePlate,
            vin = vehicleDTO.vin,
            availability = "RENTED",
            minimumScore = vehicleDTO.minimumScore,
            kilometersTravelled = vehicleDTO.kilometersTravelled,
            pendingRepairs = vehicleDTO.pendingRepairs,
            pendingCleaning = vehicleDTO.pendingCleaning
        )


        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

        val requestEntity = HttpEntity(modifyVehicleDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            VehicleDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(response.body!!.licensePlate, modifyVehicleDTO.licensePlate)
        assertEquals(response.body!!.vin, modifyVehicleDTO.vin)
    }

    @Test
    @Transactional
    @Rollback
    fun `modify vehicle - vehicle not found`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = 99L

        val modifyVehicleDTO = ModifyVehicleDTO(
            id = vehicleId, // id del veicolo già creato
            carModel = vehicleDTO.carModel,
            licensePlate = vehicleDTO.licensePlate,
            vin = vehicleDTO.vin,
            availability = "RENTED", // cambia solo questo
            minimumScore = vehicleDTO.minimumScore,
            kilometersTravelled = vehicleDTO.kilometersTravelled,
            pendingRepairs = vehicleDTO.pendingRepairs,
            pendingCleaning = vehicleDTO.pendingCleaning
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

        val requestEntity = HttpEntity(modifyVehicleDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertTrue { response.body!!.contains("Error: Vehicle with id $vehicleId not found") }
    }

    @Test
    @Transactional
    @Rollback
    fun `modify vehicle - Not Found`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model+"Not exists",
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = vehicle?.id ?: 1L


        val modifyVehicleDTO = ModifyVehicleDTO(
            id = vehicleId, // id del veicolo già creato
            carModel = vehicleDTO.carModel,
            licensePlate = vehicleDTO.licensePlate,
            vin = vehicleDTO.vin,
            availability = "RENTED", // cambia solo questo
            minimumScore = vehicleDTO.minimumScore,
            kilometersTravelled = vehicleDTO.kilometersTravelled,
            pendingRepairs = vehicleDTO.pendingRepairs,
            pendingCleaning = vehicleDTO.pendingCleaning
        )


        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

        val requestEntity = HttpEntity(modifyVehicleDTO.apply {  licensePlate = "asddghjklasdfghjk" })

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `modify vehicle - carModel not found`() {

        val createCarModelDTO = CarModelDTO(
            model = "Model X5",
            brand = "Tesla5",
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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghj5",
            vin = "VIN1234567890aaa5",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = vehicle?.id ?: 1L

        val modifyVehicleDTO = ModifyVehicleDTO(
            id = vehicleId,
            carModel = "CAR-MODEL-NOT-FOUND",
            licensePlate = vehicleDTO.licensePlate,
            vin = vehicleDTO.vin,
            availability = "RENTED",
            minimumScore = vehicleDTO.minimumScore,
            kilometersTravelled = vehicleDTO.kilometersTravelled,
            pendingRepairs = vehicleDTO.pendingRepairs,
            pendingCleaning = vehicleDTO.pendingCleaning
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

        val requestEntity = HttpEntity(modifyVehicleDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `delete vehicle - vehicle not found`() {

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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = 99L


        val url = "${getBaseUrl()}/vehicles/${vehicleId}"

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
    fun `delete note of a specific vehicle - success`() {

        val createCarModelDTO = CarModelDTO(
            model = "Model X3",
            brand = "Tesla3",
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
        val vehicleDTO = CreateVehicleDTO(
            carModel = createCarModelDTO.model,
            licensePlate = "asdfghjklasdfghj3",
            vin = "VIN1234567890aaa3",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        val carModel = createTestCarModel(createCarModelDTO)
        val vehicle = createTestVehicle(vehicleDTO)
        val vehicleId = vehicle?.id ?: 1L


        val url = "${getBaseUrl()}/vehicles/${vehicleId}"


        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)

        val responseGet = restTemplate.getForEntity(
            url,
            String::class.java
        )
        assertEquals(HttpStatus.NOT_FOUND, responseGet.statusCode)
    }


    private fun createTestCarModel(createCarModelDTO:CarModelDTO): CarModelDTO? {
        return try {
            val response = restTemplate.postForEntity(
                "${getBaseUrl()}/models/",
                createCarModelDTO,
                CarModelDTO::class.java
            )
            println("ERRORE QUI $response")
            if (response.statusCode == HttpStatus.CREATED) response.body else null
        } catch (_: Exception) {
            null
        }
    }

    private fun createTestVehicle(vehicleDTO: CreateVehicleDTO): VehicleDTO? {
        return try {
            val response = restTemplate.postForEntity(
                "${getBaseUrl()}/vehicles",
                vehicleDTO,
                VehicleDTO::class.java
            )
            println("ERRORE QUI $response")
            if (response.statusCode == HttpStatus.CREATED) response.body else null
        } catch (_: Exception) {
            null
        }
    }

    private fun createTestNote(vehicleId: Long, insertNoteDTO: InsertNoteDTO): VehicleNoteDTO? {
        return try {
            val response = restTemplate.postForEntity(
                "${getBaseUrl()}/vehicles/$vehicleId/notes",
                insertNoteDTO,
                VehicleNoteDTO::class.java
            )
            if (response.statusCode == HttpStatus.OK || response.statusCode == HttpStatus.CREATED) {
                response.body
            } else null
        } catch (_: Exception) {
            null
        }
    }

}