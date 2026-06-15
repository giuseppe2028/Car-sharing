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
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.enums.MaintenanceSortField
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.MaintenanceRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*


@AutoConfigureMockMvc
class MaintenanceControllerTest : IntegrationTest() {
    private lateinit var vehicle: VehicleDTO
    private lateinit var model: CarModelDTO

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var maintenanceRepository: MaintenanceRepository

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private val baseUrl = "/api/v1"
    private val baseUrlMaintenance = "/api/v1/vehicles"

    // Formatter per convertire LocalDate in stringa nel formato yyyy-MM-dd
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    @BeforeEach
    fun cleanBefore() {
        maintenanceRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }

    val createCarModelDTO = CarModelDTO(
        model = "Panda",
        brand = "Fiat",
        modelYear = 2000,
        infotainmentOptions = emptyList(),
        safetyFeatures = emptyList(),
        id = 0,
        displacement = 120.0,
        transmission = "MANUAL",
        dailyPrice = 90.90,
        drivetrain = "AWD",
        engineType = "ELECTRIC",
        seats = 5,
        doors = 4,
        segment = "Luxury",
        category = "SUV",
        airConditioning = true,
        luggageCapacity = 400
    )

    val createVehicleDTO = CreateVehicleDTO(
        carModel = "Panda",
        licensePlate = "AA123BB",
        vin = "11112222333344441",
        availability = Availability.AVAILABLE.toString(),
        kilometersTravelled = 12000.0,
        pendingCleaning = false,
        pendingRepairs = false,
        minimumScore = 1,
        pastDefects = emptyList()
    )


    fun createCarModel(carModelDTO: CarModelDTO): CarModelDTO {

        val result = mockMvc.post("$baseUrl/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModelDTO)
        }.andExpect {
            status { isCreated() }
        }

        return objectMapper.readValue(result.andReturn().response.contentAsString, CarModelDTO::class.java)
    }

    fun LocalDate.toDate(): Date = Date.from(this.atStartOfDay(ZoneId.systemDefault()).toInstant())


    fun createVehicle(vehicleDTO: CreateVehicleDTO): VehicleDTO {
        val result = mockMvc.post("$baseUrl/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createVehicleDTO)
        }.andExpect {
            status { isCreated() }
        }

        return objectMapper.readValue(result.andReturn().response.contentAsString, VehicleDTO::class.java)
    }

    fun createMaintenanceRecord(vehicleId: Long, maintenanceRecordDTO: MaintenanceRecordDTO): MaintenanceRecordDTO {
        val result = mockMvc.post("$baseUrlMaintenance/$vehicleId/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenanceRecordDTO)
        }.andReturn()

        val responseBody = result.response.contentAsString
        println("ERRORE QUI $responseBody")
        val maintenanceRecordResponse = objectMapper.readValue(responseBody, MaintenanceRecordDTO::class.java)
        return maintenanceRecordResponse
    }


    @Test
    fun `getMaintenances - get all maintenances of a vehicle`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)
        val maintenanceRecordDTO = MaintenanceRecordDTO(
            id = 0L,
            description = "this is sample descr",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(10).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(15).toDate()
        )
        createMaintenanceRecord(vehicle.id, maintenanceRecordDTO)
        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            param("limit", "10")
            param("page", "0")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].description") { value("this is sample descr") }
            jsonPath("$.content[0].status") { value(Status.PENDING.toString()) }
        }
    }

    @Test
    fun `getMaintenances - filter by scheduledMaintenanceDate`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)

        // Date dinamiche per test
        val scheduledDate1 = LocalDate.now().plusDays(10)
        val scheduledDate2 = LocalDate.now().plusDays(16)

        // Creo due manutenzioni con date diverse
        val maintenanceRecord1 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance on ${scheduledDate1.format(dateFormatter)}",
            status = Status.PENDING,
            scheduledMaintenanceDate = scheduledDate1.toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(15).toDate()
        )

        val maintenanceRecord2 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance on ${scheduledDate2.format(dateFormatter)}",
            status = Status.PENDING,
            scheduledMaintenanceDate = scheduledDate2.toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        createMaintenanceRecord(vehicle.id, maintenanceRecord1)
        createMaintenanceRecord(vehicle.id, maintenanceRecord2)

        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            param("limit", "10")
            param("page", "0")
            param("scheduledMaintenanceDate", scheduledDate2.format(dateFormatter))
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.content[0].description") { value("maintenance on ${scheduledDate2.format(dateFormatter)}") }
        }
    }

    // Test per il filtro maintenances per startingDate
    @Test
    fun `getMaintenances - filter by startingDate`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)

        // Date dinamiche per i test
        val requestDate1 = LocalDate.now().minusDays(1)
        val requestDate2 = LocalDate.now().minusDays(1)

        // Creo due manutenzioni con date di richiesta diverse
        val maintenanceRecord1 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance requested on ${requestDate1.format(dateFormatter)}",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(10).toDate(),
            requestMaintenanceDate = requestDate1.toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(15).toDate()
        )

        val maintenanceRecord2 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance requested on ${requestDate2.format(dateFormatter)}",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = requestDate2.toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        createMaintenanceRecord(vehicle.id, maintenanceRecord1)
        createMaintenanceRecord(vehicle.id, maintenanceRecord2)

        // Filtro per la data di inizio (startingDate)
        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            param("limit", "10")
            param("page", "0")
            param("startingDate", LocalDate.now().plusDays(15).format(dateFormatter))
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.content[0].description") { value("maintenance requested on ${requestDate2.format(dateFormatter)}") }
        }
    }

    // Test per il filtro maintenances per endingDate
    @Test
    fun `getMaintenances - filter by endingDate`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)

        // Date dinamiche per i test
        val endDate1 = LocalDate.now().plusDays(15)
        val endDate2 = LocalDate.now().plusDays(26)

        // Creo due manutenzioni con date di fine diverse
        val maintenanceRecord1 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance ending on ${endDate1.format(dateFormatter)}",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(10).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = endDate1.toDate()
        )

        val maintenanceRecord2 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance ending on ${endDate2.format(dateFormatter)}",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = endDate2.toDate()
        )

        createMaintenanceRecord(vehicle.id, maintenanceRecord1)
        createMaintenanceRecord(vehicle.id, maintenanceRecord2)

        // Filtro per la data di fine (endingDate)
        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            param("limit", "10")
            param("page", "0")
            param("endingDate", endDate1.format(dateFormatter))
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.content[0].description") { value("maintenance ending on ${endDate1.format(dateFormatter)}") }
        }
    }

    // Test per il filtro maintenances per status
    @Test
    fun `getMaintenances - filter by status`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)

        // Creo due manutenzioni con stati diversi
        val maintenanceRecord1 = MaintenanceRecordDTO(
            id = 0L,
            description = "pending maintenance",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(10).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(15).toDate()
        )

        val maintenanceRecord2 = MaintenanceRecordDTO(
            id = 0L,
            description = "completed maintenance",
            status = Status.COMPLETED,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        createMaintenanceRecord(vehicle.id, maintenanceRecord1)
        createMaintenanceRecord(vehicle.id, maintenanceRecord2)

        // Filtro per lo stato
        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            param("limit", "10")
            param("page", "0")
            param("status", Status.COMPLETED.toString())
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.length()") { value(1) }
            jsonPath("$.content[0].description") { value("completed maintenance") }
        }
    }

    // Test per l'ordinamento DESC
    @Test
    fun `getMaintenances - sorted in DESC order`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)

        // Creo tre manutenzioni con date diverse per testare l'ordinamento
        val maintenanceRecord1 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance 1",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(10).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(15).toDate()
        )

        val maintenanceRecord2 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance 2",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        val maintenanceRecord3 = MaintenanceRecordDTO(
            id = 0L,
            description = "maintenance 3",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(30).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(36).toDate()
        )

        createMaintenanceRecord(vehicle.id, maintenanceRecord1)
        createMaintenanceRecord(vehicle.id, maintenanceRecord2)
        createMaintenanceRecord(vehicle.id, maintenanceRecord3)

        // Ordino per data di manutenzione programmata in ordine decrescente
        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            param("limit", "10")
            param("page", "0")
            param("sort", MaintenanceSortField.SCHEDULEDMAINTENANCEDATE.toString())
            param("order", "desc")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content.length()") { value(3) }
            // Verifico che l'ordinamento sia decrescente (dalla più recente alla meno recente)
            jsonPath("$.content[0].description") { value("maintenance 3") }
            jsonPath("$.content[1].description") { value("maintenance 2") }
            jsonPath("$.content[2].description") { value("maintenance 1") }
        }
    }

    @Test
    fun `postMaintenanceOfSpecificVehicle - success`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)
        val maintenanceRecordDTO = MaintenanceRecordDTO(
            id = 0L,
            description = "this is sample descr",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        val result = mockMvc.post("$baseUrlMaintenance/${vehicle.id}/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(maintenanceRecordDTO)
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.description") { value("this is sample descr") }
            jsonPath("$.status") { value(Status.PENDING.toString()) }
        }
    }

    @Test
    fun `getMaintenanceOfSpecificVehicle - success`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)
        val maintenanceRecordDTO = MaintenanceRecordDTO(
            id = 0L,
            description = "this is sample descr",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        val maintenance = createMaintenanceRecord(vehicle.id, maintenanceRecordDTO)

        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances/${maintenance.id}") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.description") { value("this is sample descr") }
            jsonPath("$.status") { value(Status.PENDING.toString()) }
        }
    }

    @Test
    fun `putMaintenanceOfSpecificVehicle - success`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)
        val maintenanceRecordDTO = MaintenanceRecordDTO(
            id = 0L,
            description = "this is sample descr",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )

        val maintenance = createMaintenanceRecord(vehicle.id, maintenanceRecordDTO)
        val modifiedMaintenance = maintenance.copy(id = maintenance.id, description = "maintenance started", status = Status.ONGOING )

        mockMvc.put("$baseUrlMaintenance/${vehicle.id}/maintenances/${maintenance.id}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifiedMaintenance)
        }.andExpect {
            status { isOk() }
            jsonPath("$.description") { value("maintenance started") }
            jsonPath("$.status") { value(Status.ONGOING.toString()) }
        }
    }

    @Test
    fun `deleteMaintenanceRecordOfSpecificVehicle - success`() {
        model = createCarModel(createCarModelDTO)
        vehicle = createVehicle(createVehicleDTO)
        val maintenanceRecordDTO = MaintenanceRecordDTO(
            id = 0L,
            description = "this is sample descr",
            status = Status.PENDING,
            scheduledMaintenanceDate = LocalDate.now().plusDays(16).toDate(),
            requestMaintenanceDate = LocalDate.now().minusDays(1).toDate(),
            endMaintenanceDate = LocalDate.now().plusDays(26).toDate()
        )
        val maintenance = createMaintenanceRecord(vehicle.id, maintenanceRecordDTO)

        mockMvc.delete("$baseUrlMaintenance/${vehicle.id}/maintenances/${maintenance.id}")
            .andExpect {
                status { isOk() }
            }
        mockMvc.get("$baseUrlMaintenance/${vehicle.id}/maintenances/${maintenance.id}")
            .andExpect {
                status { isNotFound() }
            }
    }
}