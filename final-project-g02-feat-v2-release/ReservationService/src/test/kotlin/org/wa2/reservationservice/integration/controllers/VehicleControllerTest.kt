package org.wa2.reservationservice.integration.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.testcontainers.shaded.org.bouncycastle.asn1.cms.CMSAttributes.contentType
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.ReservationService
import java.text.SimpleDateFormat
import java.util.*

@AutoConfigureMockMvc
class VehicleControllerTest : IntegrationTest() {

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
    private lateinit var activeReservationRepository: ActiveReservationRepository

    @BeforeEach
    fun cleanBefore() {
        activeReservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }


    @AfterEach
    fun cleanAfter() {
        activeReservationRepository.deleteAll()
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

    @Test
    fun `get All vehicle`() {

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


        mockMvc.get("$baseUrl/vehicles") {
            param("limit", "10")
            param("page", "0")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].vin") { value( vehicleDTO.vin) }
            jsonPath("$.content[0].licensePlate") { value(vehicleDTO.licensePlate) }
            jsonPath("$.content[0].carModel") { value(vehicleDTO.carModel) }
        }
    }

    @Test
    fun `get All notes - filter by kilometers traveled`() {

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 190.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        val vehicleDTO1 = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghja",
            vin = "VIN1234567890bbbb",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)
        vehicle = createVehicle(vehicleDTO1)


        mockMvc.get("$baseUrl/vehicles") {
            param("limit", "10")
            param("page", "0")
            param("kilometersTravelled","150.0")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.size()") { value(1) }
            jsonPath("$.content[0].vin") { value(vehicleDTO1.vin) }
            jsonPath("$.content[0].licensePlate") { value(vehicleDTO1.licensePlate) }
        }
    }



    @Test
    fun `get All vehicles - filter by availability`() {

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 190.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        val vehicleDTO1 = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghja",
            vin = "VIN1234567890bbbb",
            availability = "RENTED",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)
        vehicle = createVehicle(vehicleDTO1)


        mockMvc.get("$baseUrl/vehicles") {
            param("limit", "10")
            param("page", "0")
            param("availability","AVAILABLE")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.size()") { value(1) }
            jsonPath("$.content[0].vin") { value(vehicleDTO.vin) }
            jsonPath("$.content[0].licensePlate") { value(vehicleDTO.licensePlate) }
        }
    }

    @Test
    fun `get All vehicles - order by kilometersTravelled`() {

        model = createCarModel()
        val vehicleDTO = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghjk",
            vin = "VIN1234567890aaaa",
            availability = "AVAILABLE",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 190.0,
            pendingRepairs = false,
            pendingCleaning = false
        )

        val vehicleDTO1 = CreateVehicleDTO(
            carModel = model.model,
            licensePlate = "asdfghjklasdfghja",
            vin = "VIN1234567890bbbb",
            availability = "RENTED",
            minimumScore = 2,
            pastDefects = emptyList(),
            kilometersTravelled = 150.0,
            pendingRepairs = false,
            pendingCleaning = false
        )
        vehicle = createVehicle(vehicleDTO)
        vehicle = createVehicle(vehicleDTO1)


        mockMvc.get("$baseUrl/vehicles") {
            param("limit", "10")
            param("page", "0")
            param("KILOMETERS_TRAVELED","AVAILABLE")
            param("order","desc")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.size()") { value(2) }
            jsonPath("$.content[1].licensePlate") { value(vehicleDTO1.licensePlate) }
            jsonPath("$.content[0].licensePlate") { value(vehicleDTO.licensePlate) }
        }
    }

    @Test
    fun `get vehicle - success`() {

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


        mockMvc.get("$baseUrl/vehicles/${vehicle.id}") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licensePlate") { value(vehicleDTO.licensePlate) }
            jsonPath("$.vin") { value(vehicleDTO.vin) }
        }
    }

    @Test
    fun `insertVehicle - success`() {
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

        mockMvc.post("$baseUrl/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(vehicleDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licensePlate") { value(vehicleDTO.licensePlate) }
            jsonPath("$.vin") { value(vehicleDTO.vin) }
        }
    }

    @Test
    fun `modify vehicle - success`() {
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

        val modifyVehicleDTO = ModifyVehicleDTO(
            id = vehicle.id,
            carModel = vehicleDTO.carModel,
            licensePlate = vehicleDTO.licensePlate,
            vin = vehicleDTO.vin,
            availability = "RENTED",
            minimumScore = vehicleDTO.minimumScore,
            kilometersTravelled = vehicleDTO.kilometersTravelled,
            pendingRepairs = vehicleDTO.pendingRepairs,
            pendingCleaning = vehicleDTO.pendingCleaning
        )

        mockMvc.put("$baseUrl/vehicles/${vehicle.id}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifyVehicleDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.licensePlate") { value(vehicleDTO.licensePlate) }
            jsonPath("$.vin") { value(vehicleDTO.vin) }
            jsonPath("$.availability") { value(modifyVehicleDTO.availability) }
        }
    }

    @Test
    fun `delete vehicle - success`() {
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

        mockMvc.delete("$baseUrl/vehicles/${vehicle.id}")
            .andExpect {
                status { isOk() }
            }

        //very
        mockMvc.get("$baseUrl/vehicles/${vehicle.id}")
            .andExpect {
                status { isNotFound() }
            }
    }


    @Test
    fun `insert reservation - success`() {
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

        mockMvc.delete("$baseUrl/vehicles/${vehicle.id}")
            .andExpect {
                status { isOk() }
            }

        //very
        mockMvc.get("$baseUrl/vehicles/${vehicle.id}")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    fun `getDatesForVehicle - success`() {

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


        mockMvc.get("$baseUrl/vehicles/${vehicle.id}") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licensePlate") { value(vehicleDTO.licensePlate) }
            jsonPath("$.vin") { value(vehicleDTO.vin) }
        }
    }



    fun deteNote(noteId:Long) {
        val vehicleId = vehicle.id
        mockMvc.delete("$baseUrl/vehicles/${vehicleId}/notes/${noteId}").andExpect {
            status { isOk() }
        }
    }



}