package org.wa2.reservationservice.integration

import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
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
import org.wa2.reservationservice.IntegrationTest1
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NoteE2ETest : IntegrationTest1() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var noteRepository: NoteRepository


    private fun getBaseUrl() = "http://localhost:$port/api/v1"

    companion object {
        const val TEST_USERNAME = "testuser123"
        const val TEST_USER_ID = 1L
    }


    @BeforeEach
    fun cleanBefore() {
        noteRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }



    @Test
    @Transactional
    @Rollback
    fun `get all notes of a specific vehicle - success`() {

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
        val vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val note = createTestNote(vehicleId,noteDTO)


        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetAllNotesDTO>>() {}
        )

            assertEquals(HttpStatus.OK, response.statusCode)
            assertNotNull(response.body)
            assertEquals("Test note", response.body!!.content[0].note)
            assertEquals("Test Author", response.body!!.content[0].author)

        deleteNoteCarModelVehicle(carModel!!.id, vehicleId, note!!.id)

        }

    @Test
    @Transactional
    @Rollback
    fun `get all notes of a specific vehicle - vehicleNotFound`() {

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
        val vehicleId = 99L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<GetAllNotesDTO>>() {}
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)



    }


    @Test
    @Transactional
    @Rollback
    fun `get single note of a specific vehicle - success`() {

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
        val vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val note = createTestNote(vehicleId,noteDTO)
        val noteId = note?.id ?: 1L


        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        val response = restTemplate.getForEntity(
            url,
            GetAllNotesDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals("Test note", response.body!!.note)
        assertEquals("Test Author", response.body!!.author)

        deleteNoteCarModelVehicle(carModel!!.id, vehicleId, note!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `get single note of a specific vehicle - vehicleNotFound`() {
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

        // Use a non-existent vehicle ID for the test
        val nonExistentVehicleId = 99L
        val noteId = 1L // Any note ID

        val url = "${getBaseUrl()}/vehicles/${nonExistentVehicleId}/notes/${noteId}"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        // Clean up only the entities that were actually created
        deleteNoteCarModelVehicle(carModel?.id, vehicle?.id, null)
    }

    @Test
    @Transactional
    @Rollback
    fun `get single note of a specific vehicle - Note not found`() {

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
        val vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val note = createTestNote(vehicleId,noteDTO)
        val noteId = 99L


        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertTrue { response.body!!.contains("Vehicle note not found") }

        deleteNoteCarModelVehicle(carModel!!.id, vehicle!!.id, note!!.id)

    }


    @Test
    @Transactional
    @Rollback
    fun `insert note of a specific vehicle - success`() {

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
        val vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes"

        val response = restTemplate.postForEntity(
            url,
            noteDTO,
            VehicleNoteDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertEquals(response.body!!.note, "Test note")
        assertEquals(response.body!!.author, "Test Author")

        deleteNoteCarModelVehicle(carModel!!.id, vehicleId, response.body!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `insert note of a specific vehicle - Bad Request`() {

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
        val vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes"

        val response = restTemplate.postForEntity(
            url,
            noteDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        deleteNoteCarModelVehicle(carModel!!.id, vehicleId, null)

    }

    @Test
    @Transactional
    @Rollback
    fun `insert note of a specific vehicle - Vehicle Not found`() {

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
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes"

        val response = restTemplate.postForEntity(
            url,
            noteDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        deleteNoteCarModelVehicle(carModel!!.id, vehicle!!.id, null)

    }


    @Test
    @Transactional
    @Rollback
    fun `modify note of a specific vehicle - success`() {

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
            licensePlate = "asdfghjklasdfghjl",
            vin = "VIN1234567890aaap",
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
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId,noteDTO)
        val noteId = note?.id ?: 1L
        val modifyNoteDTO = ModifyNoteDTO(
            id = noteId,
            note = "Updated note content",
            noteDate = Date(),
            author = "Updated Author",
            vehicleId = 42L
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        val requestEntity = HttpEntity(modifyNoteDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)

        deleteNoteCarModelVehicle(carModel!!.id, vehicleId, note!!.id)


    }

    @Test
    @Transactional
    @Rollback
    fun `modify note of a specific vehicle - note not found`() {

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
        val vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId,noteDTO)
        val noteId = 99L
        val modifyNoteDTO = ModifyNoteDTO(
            id = 99L,
            note = "Updated note content",
            noteDate = Date(),
            author = "Updated Author",
            vehicleId = 42L
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        val requestEntity = HttpEntity(modifyNoteDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        deleteNoteCarModelVehicle(carModel!!.id, vehicle!!.id, note!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `modify note of a specific vehicle - vehicle not found`() {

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
        var vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId,noteDTO)
        vehicleId = 99L
        val noteId = note?.id ?: 1L
        val modifyNoteDTO = ModifyNoteDTO(
            id = noteId,
            note = "Updated note content",
            noteDate = Date(),
            author = "Updated Author",
            vehicleId = 99L
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        val requestEntity = HttpEntity(modifyNoteDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertTrue { response.body!!.contains("Vehicle not found") }

        deleteNoteCarModelVehicle(carModel!!.id, vehicle!!.id, note!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `modify note of a specific vehicle - Bad Request`() {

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
        var vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId,noteDTO)
        val noteId = note?.id ?: 1L
        val modifyNoteDTO = ModifyNoteDTO(
            id = noteId,
            note = "",
            noteDate = Date(),
            author = "Updated Author",
            vehicleId = vehicleId
        )

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        val requestEntity = HttpEntity(modifyNoteDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)

        deleteNoteCarModelVehicle(carModel!!.id, vehicleId, note!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `delete note of a specific vehicle - note not found`() {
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
        val vehicleId = vehicle?.id ?: 1L

        // Create a note to have a valid vehicle, but then try to delete a non-existent note
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId, noteDTO)

        // Use a non-existent note ID
        val nonExistentNoteId = 99L

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${nonExistentNoteId}"

        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

        // Clean up the entities that were actually created
        deleteNoteCarModelVehicle(carModel?.id, vehicleId, note?.id)
    }

    @Test
    @Transactional
    @Rollback
    fun `delete note of a specific vehicle - vehicle not found`() {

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
        var vehicleId = vehicle?.id ?: 1L
        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId,noteDTO)
        vehicleId = 99L
        val noteId = note?.id ?: 1L

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"


        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertTrue { response.body!!.contains("Vehicle not found") }

        deleteNoteCarModelVehicle(carModel!!.id, vehicle!!.id, note!!.id)

    }

    @Test
    @Transactional
    @Rollback
    fun `delete note of a specific vehicle - success`() {
        val createCarModelDTO = CarModelDTO(
            model = "Model XY",
            brand = "Teslaa",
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
            licensePlate = "asdfghjklasdfghjl",
            vin = "VIN1234567890aaal",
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

        val noteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicleId
        )
        val note = createTestNote(vehicleId, noteDTO)
        val noteId = note?.id ?: 1L

        val url = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"

        // Delete the note
        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)

        // Verify the note was deleted by trying to get it
        val responseGet = restTemplate.getForEntity(
            url,
            String::class.java
        )
        assertEquals(HttpStatus.NOT_FOUND, responseGet.statusCode)

        // Clean up remaining entities (note is already deleted)
        deleteNoteCarModelVehicle(carModel?.id, vehicleId, null)
    }


    private fun createTestCarModel(createCarModelDTO:CarModelDTO): CarModelDTO? {
        return try {
            val response = restTemplate.postForEntity(
                "${getBaseUrl()}/models/",
                createCarModelDTO,
                CarModelDTO::class.java
            )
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

    private fun deleteNoteCarModelVehicle(carModelId: Long?, vehicleId: Long?, noteId: Long?) {
        // Delete note first (if exists)
        if (noteId != null && vehicleId != null) {
            try {
                val noteUrl = "${getBaseUrl()}/vehicles/${vehicleId}/notes/${noteId}"
                val deleteNoteResponse = restTemplate.exchange(
                    noteUrl,
                    HttpMethod.DELETE,
                    null,
                    String::class.java
                )
                // Don't assert status here - note might not exist
                println("Note deletion response: ${deleteNoteResponse.statusCode}")
            } catch (e: Exception) {
                println("Failed to delete note $noteId: ${e.message}")
            }
        }

        // Delete vehicle second (if exists)
        if (vehicleId != null) {
            try {
                val vehicleUrl = "${getBaseUrl()}/vehicles/${vehicleId}"
                val deleteVehicleResponse = restTemplate.exchange(
                    vehicleUrl,
                    HttpMethod.DELETE,
                    null,
                    String::class.java
                )
                // Don't assert status here - vehicle might not exist
                println("Vehicle deletion response: ${deleteVehicleResponse.statusCode}")
            } catch (e: Exception) {
                println("Failed to delete vehicle $vehicleId: ${e.message}")
            }
        }

        // Delete car model last (if exists)
        if (carModelId != null) {
            try {
                val carModelUrl = "${getBaseUrl()}/models/${carModelId}"
                val deleteCarModelResponse = restTemplate.exchange(
                    carModelUrl,
                    HttpMethod.DELETE,
                    null,
                    String::class.java
                )
                // Don't assert status here - car model might not exist
                println("CarModel deletion response: ${deleteCarModelResponse.statusCode}")
            } catch (e: Exception) {
                println("Failed to delete car model $carModelId: ${e.message}")
            }
        }
    }


}