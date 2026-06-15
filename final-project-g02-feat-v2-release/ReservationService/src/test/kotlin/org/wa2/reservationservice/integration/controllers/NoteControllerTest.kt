package org.wa2.reservationservice.integration.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import java.text.SimpleDateFormat
import java.util.*

@AutoConfigureMockMvc
class NoteControllerTest : IntegrationTest() {

    private lateinit var vehicle:VehicleDTO
    private lateinit var model: CarModelDTO
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private val baseUrl = "/api/v1"

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var noteRepository: NoteRepository

    @BeforeEach
    fun cleanBefore() {
        noteRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }

    fun createCarModel(): CarModelDTO {
        val createCarModelDTO = CarModelDTO(
            model = "Model X",
            brand = "Tesla",
            modelYear = 2022,
            infotainmentOptions = emptyList(),
            safetyFeatures = emptyList(),
            id = 0,  // L'ID dovrebbe essere ignorato dal server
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

    fun createVehicle(vehicleDTO:CreateVehicleDTO): VehicleDTO {
        val result = mockMvc.post("$baseUrl/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicleDTO)
        }.andExpect {
            status { isCreated() }
        }

        return objectMapper.readValue(result.andReturn().response.contentAsString, VehicleDTO::class.java)
    }

    fun createNote(vehicleDTO: VehicleDTO,insertNoteDTO: InsertNoteDTO):VehicleNoteDTO {

        val result = mockMvc.post("$baseUrl/vehicles/${vehicleDTO.id}/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(insertNoteDTO)
        }.andReturn()

        val responseBody = result.response.contentAsString
        val noteResponse = objectMapper.readValue(responseBody, VehicleNoteDTO::class.java)
        return noteResponse
    }

    @Test
    fun `get All notes`() {

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )


        vehicle = createVehicle(vehicleDTO)
        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )
        createNote(vehicle,insertNoteDTO)


        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes") {
            param("limit", "10")
            param("page", "0")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].note") { value("Test note") }
            jsonPath("$.content[0].author") { value("Test Author") }
        }
    }

    @Test
    fun `get All notes - filter by starting date`() {

        val formatter = SimpleDateFormat("yyyy-MM-dd")
        val futureDate = Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000)
        val formattedDate = formatter.format(futureDate)


        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)


        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )
        createNote(vehicle,insertNoteDTO)


        val insertNoteDTO2 = InsertNoteDTO(
            note = "Test note1",
            noteDate = Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000),
            author = "Test Author1",
            vehicleId = vehicle.id
        )
        createNote(vehicle,insertNoteDTO2)

        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes") {
            param("limit", "10")
            param("page", "0")
            param("startingDate","$formattedDate")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].note") { value("Test note1") }
            jsonPath("$.content[0].author") { value("Test Author1") }
        }
    }

    @Test
    fun `get All notes - filter by Author`() {

        val formatter = SimpleDateFormat("yyyy-MM-dd")
        val futureDate = Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000)
        val formattedDate = formatter.format(futureDate)

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)


        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )

        val insertNoteDTO2 = InsertNoteDTO(
            note = "Test note1",
            noteDate = Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000),
            author = "Test Author1",
            vehicleId = vehicle.id
        )

        createNote(vehicle,insertNoteDTO)
        createNote(vehicle,insertNoteDTO2)

        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes") {
            param("limit", "10")
            param("page", "0")
            param("author","Test Author")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].note") { value("Test note") }
            jsonPath("$.content[0].author") { value("Test Author") }
        }
    }

    @Test
    fun `get All notes - filter by endingDate `() {

        val formatter = SimpleDateFormat("yyyy-MM-dd")
        val futureDate = Date(System.currentTimeMillis() + 4 * 24 * 60 * 60 * 1000)
        val formattedDate = formatter.format(futureDate)

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)


        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )

        val insertNoteDTO2 = InsertNoteDTO(
            note = "Test note1",
            noteDate = Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000),
            author = "Test Author1",
            vehicleId = vehicle.id
        )

        createNote(vehicle,insertNoteDTO)
        createNote(vehicle,insertNoteDTO2)

        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes") {
            param("limit", "10")
            param("page", "0")
            param("author","Test Author")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
        }
    }

    @Test
    fun `get All notes -  with order`() {

        val formatter = SimpleDateFormat("yyyy-MM-dd")
        val futureDate = Date(System.currentTimeMillis() + 4 * 24 * 60 * 60 * 1000)
        val formattedDate = formatter.format(futureDate)

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)

        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Jest Author",
            vehicleId = vehicle.id
        )

        val insertNoteDTO2 = InsertNoteDTO(
            note = "Test note1",
            noteDate = Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000),
            author = "Test Author1",
            vehicleId = vehicle.id
        )

        createNote(vehicle, insertNoteDTO)
        createNote(vehicle, insertNoteDTO2)

        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes") {
            param("limit", "10")
            param("page", "0")
            param("sort", "AUTHOR")
            param("order", "desc")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].note") { value("Test note1") }
            jsonPath("$.content[1].note") { value("Test note") }
            jsonPath("$.content[0].author") { value("Test Author1") }
            jsonPath("$.content[1].author") { value("Jest Author") }
        }
    }

    @Test
    fun `getNotesOfSpecificVehicle - success`() {

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        vehicle = createVehicle(vehicleDTO)
        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )
        val note = createNote(vehicle,insertNoteDTO)


        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes/${note.id}") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.note") { value("Test note") }
            jsonPath("$.author") { value("Test Author") }
        }
    }

    @Test
    fun `postNotesOfSpecificVehicle - success`() {
        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        vehicle = createVehicle(vehicleDTO)
        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )

        mockMvc.post("$baseUrl/vehicles/${vehicle.id}/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(insertNoteDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.note") { value("Test note") }
            jsonPath("$.author") { value("Test Author") }
        }
    }

    @Test
    fun `modifyNoteOfSpecificVehicle - success`() {
        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)

        // Crea la nota
        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )
        val response = mockMvc.post("$baseUrl/vehicles/${vehicle.id}/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(insertNoteDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isCreated() }
        }.andReturn()

        val noteCreated = objectMapper.readValue(response.response.contentAsString, VehicleNoteDTO::class.java)

        val modifyNoteDTO = ModifyNoteDTO(
            id = noteCreated.id,
            note = "Updated note",
            noteDate = Date(),
            author = "Updated Author",
            vehicleId = vehicle.id
        )

        mockMvc.put("$baseUrl/vehicles/${vehicle.id}/notes/${noteCreated.id}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifyNoteDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.note") { value("Updated note") }
            jsonPath("$.author") { value("Updated Author") }
        }
    }

    @Test
    fun `deleteNoteOfSpecificVehicle - success`() {
        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)

        val insertNoteDTO = InsertNoteDTO(
            note = "Test note",
            noteDate = Date(),
            author = "Test Author",
            vehicleId = vehicle.id
        )
        val response = mockMvc.post("$baseUrl/vehicles/${vehicle.id}/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(insertNoteDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isCreated() }
        }.andReturn()

        val noteCreated = objectMapper.readValue(response.response.contentAsString, VehicleNoteDTO::class.java)

        mockMvc.delete("$baseUrl/vehicles/${vehicle.id}/notes/${noteCreated.id}")
            .andExpect {
                status { isOk() }
            }

        //very
        mockMvc.get("$baseUrl/vehicles/${vehicle.id}/notes/${noteCreated.id}")
            .andExpect {
                status { isNotFound() }
            }
    }
}