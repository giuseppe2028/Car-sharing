package org.wa2.reservationservice.integration.services

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.enums.MaintenanceSortField
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.MaintenanceRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.CarModelService
import org.wa2.reservationservice.services.MaintenanceService
import org.wa2.reservationservice.services.VehicleService
import java.text.SimpleDateFormat
import kotlin.test.assertEquals

@Transactional
class MaintenanceServiceTest : IntegrationTest() {

    @Autowired
    private lateinit var maintenanceService: MaintenanceService

    @Autowired
    private lateinit var maintenanceRepository : MaintenanceRepository

    @Autowired
    private lateinit var vehicleService : VehicleService

    @Autowired
    private lateinit var vehicleRepository : VehicleRepository

    @Autowired
    private lateinit var carModelService : CarModelService

    @Autowired
    private lateinit var carModelRepository : CarModelRepository

    @BeforeEach
    fun cleanBefore(){
        carModelRepository.deleteAll()
        vehicleRepository.deleteAll()
        maintenanceRepository.deleteAll()
    }


    val createCarModelDTO = CarModelDTO(
        model = "Panda",
        brand = "Fiat",
        modelYear = 2000,
        infotainmentOptions = listOf(),
        safetyFeatures = listOf(),
        id = 1,
        displacement = 100.0,
        transmission = "MANUAL",
        dailyPrice = 65.60,
        drivetrain = "FWD",
        engineType = "DIESEL",
        seats = 5,
        doors = 4,
        segment = "Segment",
        category = "SUV",
        airConditioning = true,
        luggageCapacity = 400
    )

    val createVehicleDTO = CreateVehicleDTO(
        carModel = "Panda",
        licensePlate = "asdfghjklasdfghjk",
        vin = "asdfghjklasdfghjk",
        availability = "AVAILABLE",
        minimumScore = 2,
        pastDefects = listOf(),
        kilometersTravelled = 300.2,
        pendingRepairs = false,
        pendingCleaning = false,
    )

    val createMaintenanceRecordDTO = MaintenanceRecordDTO(
        id = 1L,
        description = "this is some description",
        status = Status.PENDING,
        scheduledMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-06-02"),
        requestMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-04-25"),
        endMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-06-05")
    )

    @Transactional
    @Test
    fun `getAllMaintenancesFromVehicle - returns list of all maintenance records for a vehicle`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        val result = maintenanceService.getAllMaintenancesFromVehicle(
            limit = 2,
            page = 0,
            vehicleId = vehicleDTO.id,
            scheduledMaintenanceDate = null,
            status = null,
            startingDate = null,
            endingDate = null,
            sort = null,
            order = null
        )
        val content = result.content.first()

        assertEquals(1,result.totalElements)
        assertEquals(maintenanceRecordDTO.description, content.description)
        assertEquals(maintenanceRecordDTO.status, content.status)
        assertEquals(maintenanceRecordDTO.scheduledMaintenanceDate, content.scheduledMaintenanceDate)
        assertEquals(maintenanceRecordDTO.requestMaintenanceDate, content.requestMaintenanceDate)
        assertEquals(maintenanceRecordDTO.endMaintenanceDate, content.endMaintenanceDate)
    }

    @Test
    fun `getAllMaintenancesFromVehicle - LimitPageNotValidException`(){
        val createCarModel = carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        assertThrows<LimitPageNotValidException> {
            maintenanceService.getAllMaintenancesFromVehicle(
                limit = 2,
                page = -1,
                vehicleId = vehicleDTO.id,
                scheduledMaintenanceDate = null,
                status = null,
                startingDate = null,
                endingDate = null,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `getAllMaintenancesFromVehicle - SortNotValidException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        assertThrows<SortNotValidException> {
            maintenanceService.getAllMaintenancesFromVehicle(
                limit = 2,
                page = 0,
                vehicleId = vehicleDTO.id,
                scheduledMaintenanceDate = null,
                status = null,
                startingDate = null,
                endingDate = null,
                sort = MaintenanceSortField.REQUESTDATE,
                order = "some value"
            )
        }
    }

    @Test
    fun `getAllMaintenancesFromVehicle - VehicleNotFoundException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val dummyVehicleId = 100L
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        assertThrows<VehicleNotFoundException> {
            maintenanceService.getAllMaintenancesFromVehicle(
                limit = 2,
                page = 0,
                vehicleId = dummyVehicleId,
                scheduledMaintenanceDate = null,
                status = null,
                startingDate = null,
                endingDate = null,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `insertMaintenanceRecord - success`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)

        val result = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        assertEquals(createMaintenanceRecordDTO.status, result.status)
        assertEquals(createMaintenanceRecordDTO.requestMaintenanceDate, result.requestMaintenanceDate)
        assertEquals(createMaintenanceRecordDTO.scheduledMaintenanceDate, result.scheduledMaintenanceDate)
        assertEquals(createMaintenanceRecordDTO.endMaintenanceDate, result.endMaintenanceDate)

    }

    @Test
    fun `insertMaintenanceRecord - ErrorDateException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<ErrorDateException> {
            maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO.copy(
                scheduledMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-06-10"),
                endMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-06-03")), vehicleDTO.id)
        }
    }

    @Test
    fun `insertMaintenanceRecord - VehicleNotFoundException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val dummyVehicleId = 100L

        assertThrows<VehicleNotFoundException> {
            maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, dummyVehicleId)
        }
    }

    @Test
    fun `getMaintenanceFromVehicleById - success`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        val result = maintenanceService.getMaintenanceFromVehicleById(vehicleDTO.id, maintenanceRecordDTO.id)

        assertEquals(maintenanceRecordDTO.id, result.id)
        assertEquals(maintenanceRecordDTO.status, result.status)
        assertEquals(maintenanceRecordDTO.requestMaintenanceDate, result.requestMaintenanceDate)
        assertEquals(maintenanceRecordDTO.scheduledMaintenanceDate, result.scheduledMaintenanceDate)
        assertEquals(maintenanceRecordDTO.endMaintenanceDate, result.endMaintenanceDate)
        assertEquals(maintenanceRecordDTO.description, result.description)
    }

    @Test
    fun `getMaintenanceFromVehicleById - MaintenanceRecordNotFoundException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val dummyMaintenanceRecordId = 100L
        assertThrows<MaintenanceRecordNotFoundException> {
            maintenanceService.getMaintenanceFromVehicleById(vehicleDTO.id, dummyMaintenanceRecordId)
        }
    }

    @Test
    fun `modifyMaintenanceRecord - success`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        val maintenanceRecordDTOtoModify = maintenanceRecordDTO.copy(id = maintenanceRecordDTO.id, status = Status.COMPLETED, description = "maintenance done")

        val result = maintenanceService.modifyMaintenanceRecord(vehicleDTO.id, maintenanceRecordDTO.id, maintenanceRecordDTOtoModify)

        assertEquals(maintenanceRecordDTOtoModify.status, result.status)
        assertEquals(maintenanceRecordDTOtoModify.description, maintenanceRecordDTOtoModify.description)

    }

    @Test
    fun `modifyMaintenanceRecord - ResponseStatusException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)
        val dummyMaintenanceRecordId = 100L
        val maintenanceRecordDTOtoModify = maintenanceRecordDTO.copy(id = maintenanceRecordDTO.id, status = Status.COMPLETED, description = "maintenance done")
        assertThrows<ResponseStatusException> {
            maintenanceService.modifyMaintenanceRecord(
                vehicleDTO.id,
                dummyMaintenanceRecordId,
                maintenanceRecordDTOtoModify
            )
        }
    }

    @Test
    fun `modifyMaintenanceRecord - ErrorDateException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        val maintenanceRecordDTOtoModify = maintenanceRecordDTO.copy(id = maintenanceRecordDTO.id, status = Status.COMPLETED, description = "maintenance done",
            scheduledMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-06-02"), endMaintenanceDate = SimpleDateFormat("yyyy-MM-dd").parse("2025-06-01"))
        assertThrows<ErrorDateException> {
            maintenanceService.modifyMaintenanceRecord(
                vehicleDTO.id,
                maintenanceRecordDTO.id,
                maintenanceRecordDTOtoModify
            )
        }
    }

    @Test
    fun `modifyMaintenanceRecord - VehicleNotFoundException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)
        val dummyVehicleId = 100L
        val maintenanceRecordDTOtoModify = maintenanceRecordDTO.copy(id = maintenanceRecordDTO.id, status = Status.COMPLETED, description = "maintenance done")
        assertThrows<VehicleNotFoundException> {
            maintenanceService.modifyMaintenanceRecord(
                dummyVehicleId,
                maintenanceRecordDTO.id,
                maintenanceRecordDTOtoModify
            )
        }
    }

    @Test
    fun `modifyMaintenanceRecord - MaintenanceRecordNotFoundException`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)
        val dummyMaintenanceRecordId = 100L
        val maintenanceRecordDTOtoModify = maintenanceRecordDTO.copy(id = dummyMaintenanceRecordId, status = Status.COMPLETED, description = "maintenance done")

        assertThrows<MaintenanceRecordNotFoundException> {
            maintenanceService.modifyMaintenanceRecord(
                vehicleDTO.id,
                dummyMaintenanceRecordId,
                maintenanceRecordDTOtoModify
            )
        }
    }

    @Test
    fun `modifyMaintenanceRecord - MismatchBetweenVehicleIdAndMaintenanceRecordId`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val vehicleDTO2 = vehicleService.insertVehicle(createVehicleDTO.copy(licensePlate = "1234123412341234", vin = "11112222333344445"))
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        val maintenanceRecordDTOtoModify = maintenanceRecordDTO.copy(id = maintenanceRecordDTO.id, status = Status.COMPLETED, description = "maintenance done")
        assertThrows<MismatchBetweenVehicleIdAndMaintenanceRecordId> {
            maintenanceService.modifyMaintenanceRecord(
                vehicleDTO2.id,
                maintenanceRecordDTO.id,
                maintenanceRecordDTOtoModify
            )
        }
    }

    @Test
    fun `deleteMaintenanceRecord - success`(){
        carModelService.insertCarModel(createCarModelDTO)
        val vehicleDTO = vehicleService.insertVehicle(createVehicleDTO)
        val maintenanceRecordDTO = maintenanceService.insertMaintenanceRecord(createMaintenanceRecordDTO, vehicleDTO.id)

        maintenanceService.deleteMaintenanceRecord(vehicleDTO.id, maintenanceRecordDTO.id)
        assertThrows<MaintenanceRecordNotFoundException> {
            maintenanceService.deleteMaintenanceRecord(vehicleDTO.id, maintenanceRecordDTO.id)
        }
    }

    @Test
    fun `deleteMaintenanceRecord - MaintenanceRecordNotFoundException`(){
        val dummyVehicleId = 100L
        val dummyMaintenanceRecordId = 99L

        assertThrows<MaintenanceRecordNotFoundException> {
            maintenanceService.deleteMaintenanceRecord(dummyVehicleId, dummyMaintenanceRecordId)
        }
    }
}