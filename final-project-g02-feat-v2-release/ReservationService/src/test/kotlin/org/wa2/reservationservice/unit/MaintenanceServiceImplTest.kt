package org.wa2.reservationservice.unit

import io.mockk.*
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.MaintenanceRecordDTO
import org.wa2.reservationservice.dtos.toDTO
import org.wa2.reservationservice.dtos.toEntity
import org.wa2.reservationservice.entities.*
import org.wa2.reservationservice.enums.MaintenanceSortField
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.repositories.MaintenanceRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.MaintenanceServiceImpl
import org.wa2.reservationservice.unit.util.createMaintenanceRecord
import org.wa2.reservationservice.unit.util.createTestVehicle
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class MaintenanceServiceImplTest {

    /**
     * getAllMaintenancesFromVehicle
     */
    @Test
    fun `getAllMaintenancesFromVehicle - provide valid page, limit and vehicle id, should retrieve all maintenance records for that vehicle`() {
        // ARRANGE
        val vehicleId = 1L
        val vehicle = createTestVehicle()
        val maintenanceRecord = createMaintenanceRecord()
        val page = 0
        val limit = 10
        val pageResult = PageImpl(listOf(maintenanceRecord))


        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findVehicleById((vehicleId)) } returns vehicle
        val maintenanceRepo = mockk<MaintenanceRepository>()
        every { maintenanceRepo.findAll(any(), PageRequest.of(page, limit))} returns pageResult

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT
        val result = service.getAllMaintenancesFromVehicle(limit, page, vehicleId, null, null, null, null, null, null)
        // ASSERT
        assertEquals(1, result.totalElements)
        assertEquals(maintenanceRecord.id, result.content.first().id)
        verifySequence {
            vehicleRepo.findVehicleById((vehicleId))
            maintenanceRepo.findAll(any(), PageRequest.of(page, limit))
        }
    }

    @Test
    fun `getAllMaintenancesFromVehicle - provide negative limit, should throw LimitPageNotValidException`() {
        // ARRANGE
        val vehicleId = 1L
        val page = 0
        val limit = -1

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val maintenanceRepo = mockk<MaintenanceRepository>()
                val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> { service.getAllMaintenancesFromVehicle(limit, page, vehicleId, null, null, null, null, null, null) }
        assertEquals("Limit or page must be greater than zero", exception.message)
        verify{
            vehicleRepo wasNot Called
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `getAllMaintenancesFromVehicle - provide negative page, should throw LimitPageNotValidException`() {
        // ARRANGE
        val vehicleId = 1L
        val page = -1
        val limit = 10

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val maintenanceRepo = mockk<MaintenanceRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> { service.getAllMaintenancesFromVehicle(limit, page, vehicleId, null, null, null, null, null, null) }
        assertEquals("Limit or page must be greater than zero", exception.message)
        verify{
            vehicleRepo wasNot Called
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `getAllMaintenancesFromVehicle - provide negative page and negative limit, should throw LimitPageNotValidException`() {
        // ARRANGE
        val vehicleId = 1L
        val page = -10
        val limit = -1

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val maintenanceRepo = mockk<MaintenanceRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> { service.getAllMaintenancesFromVehicle(limit, page, vehicleId, null, null, null, null, null, null) }
        assertEquals("Limit or page must be greater than zero", exception.message)
        verify{
            vehicleRepo wasNot Called
            maintenanceRepo wasNot Called
        }
    }


    @Test
    fun `getAllCarModels - provide valid sort, vehicle id and invalid order, should throw SortNotValidException`() {
        // ARRANGE
        val vehicleId = 1L
        val page = 0
        val limit = 10

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val maintenanceRepo = mockk<MaintenanceRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<SortNotValidException> { service.getAllMaintenancesFromVehicle(limit, page, vehicleId, null, null, null, null,
            MaintenanceSortField.REQUESTDATE, "some value") }
        assertEquals("order must be 'asc' or 'desc' when sort is provided", exception.message)
        verify{
            vehicleRepo wasNot Called
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `getAllMaintenancesFromVehicle - provide invalid vehicle id, should throw VehicleNotFoundException`(){
        // ARRANGE
        val vehicleId = 2L
        val maintenanceRecord = createMaintenanceRecord()
        val page = 0
        val limit = 10

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findVehicleById((vehicleId)) } returns null
        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<VehicleNotFoundException> {
            service.getAllMaintenancesFromVehicle(limit, page, vehicleId, null, null, null, null, null, null)
        }
        assertEquals("Vehicle not found", exception.message)
        verify (exactly = 1) {
            vehicleRepo.findVehicleById((vehicleId))
        }
        verify {
            maintenanceRepo wasNot Called
        }
    }

    /**
     * getMaintenanceFromVehicleById
     */
    @Test
    fun `getMaintenanceFromVehicleById - provide valid maintenance id and valid vehicle id, should retrieve corresponding maintenance record`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecord : MaintenanceRecord = MaintenanceRecord(
            id = 5L,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { maintenanceRepo.findMaintenanceRecordByVehicleId(vehicleId, maintenanceId) } returns maintenanceRecord

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT
        val maintenanceRecordDTO : MaintenanceRecordDTO = service.getMaintenanceFromVehicleById(vehicleId, maintenanceId)

        // ASSERT
        assertEquals(maintenanceRecordDTO, maintenanceRecord.toDTO())
        verify (exactly = 1){
            maintenanceRepo.findMaintenanceRecordByVehicleId(vehicleId, maintenanceId)
        }
    }

    @Test
    fun `getMaintenanceFromVehicleById - provide INVALID maintenance id and any vehicle id, should throw MaintenanceRecordNotFoundException`() {
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L

        val maintenanceRepo : MaintenanceRepository = spyk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = spyk<VehicleRepository>()
        every { maintenanceRepo.findMaintenanceRecordByVehicleId(vehicleId, maintenanceId) } returns null

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<MaintenanceRecordNotFoundException> {
            service.getMaintenanceFromVehicleById(vehicleId, maintenanceId)
        }
        Assertions.assertThat(exception.message).contains("Maintenance with ID $maintenanceId not found")
        verify (exactly = 1) {
            maintenanceRepo.findMaintenanceRecordByVehicleId(vehicleId, maintenanceId)
        }
    }

    /**
     * insertMaintenanceRecord
     */
    @Test
    fun `insertMaintenanceRecord - provide valid maintenance record (with a valid vehicle id), should insert it`() {
        // ARRANGE
        val car :CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val vehicleId : Long = 1L
        val vehicle : Vehicle = Vehicle(
            id = vehicleId,
            carModel = car,
            licensePlate = "AB123CD",
            vin = "111122223333444445",
            availability = "AVAILABLE",
            kilometersTravelled = 1200.00,
            pendingCleaning = false,
            pendingRepairs = false,
            minimumScore = 1
        )
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )
        val maintenanceRecord :MaintenanceRecord = maintenanceRecordDTO.toEntity().apply {
            this.vehicle = vehicle
        }

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findById(vehicleId) } returns Optional.of(vehicle)
        every { maintenanceRepo.save(any())} returns maintenanceRecord

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT
        val result = service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)

        // ASSERT
        assertEquals(result, maintenanceRecordDTO)
        verifySequence {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `insertMaintenanceRecord - provide maintenance record with scheduled date before request date, should throw ErrorDateException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 1, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<ErrorDateException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error in date, scheduled date is before request date or end date is before scheduled date")
        verify (exactly = 0) {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `insertMaintenanceRecord - provide maintenance record with end date before scheduled date, should throw ErrorDateException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 1),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<ErrorDateException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error in date, scheduled date is before request date or end date is before scheduled date")
        verify (exactly = 0) {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `insertMaintenanceRecord - provide maintenance record with scheduled date before request date AND end date before scheduled date, should throw ErrorDateException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 3, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 3, 1),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<ErrorDateException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error in date, scheduled date is before request date or end date is before scheduled date")
        verify (exactly = 0) {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `insertMaintenanceRecord - provide maintenance record with invalid vehicle id, should throw VehicleNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 99L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { vehicleRepo.findById(vehicleId) } throws VehicleNotFoundException("Vehicle with ID $vehicleId not found")

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<VehicleNotFoundException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Vehicle with ID $vehicleId not found")
        verify (exactly = 1) {
            vehicleRepo.findById(vehicleId)
        }
        verify {
            maintenanceRepo wasNot Called
        }
    }

    /**
     * modifyMaintenanceRecord
     */
    @Test
    fun `modifyMaintenanceRecord - provide valid vehicle id, valid maintenance record id and new maintenance record data, should modify maintenance record data`() {
        // ARRANGE
        val car :CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val vehicleId : Long = 1L
        val vehicle : Vehicle = Vehicle(
            id = vehicleId,
            carModel = car,
            licensePlate = "AB123CD",
            vin = "111122223333444445",
            availability = "AVAILABLE",
            kilometersTravelled = 1200.00,
            pendingCleaning = false,
            pendingRepairs = false,
            minimumScore = 1
        )
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )
        val maintenanceRecord :MaintenanceRecord = maintenanceRecordDTO.toEntity().apply {
            this.vehicle = vehicle
            requestMaintenanceDate = maintenanceRecordDTO.requestMaintenanceDate
            endMaintenanceDate = maintenanceRecordDTO.endMaintenanceDate
            scheduledMaintenanceDate = maintenanceRecordDTO.scheduledMaintenanceDate
            description = maintenanceRecordDTO.description
            status = maintenanceRecordDTO.status
        }


        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findById(vehicleId) } returns Optional.of(vehicle)
        every { maintenanceRepo.findById(maintenanceId) } returns Optional.of(maintenanceRecord)
        every { maintenanceRepo.save(any()) } returns maintenanceRecord

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT
        val result = service.modifyMaintenanceRecord(vehicleId, maintenanceId, maintenanceRecordDTO)

        // ASSERT
        assertEquals(result, maintenanceRecord.toDTO())
        verifySequence {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.findById(maintenanceId)
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide mismatching ids for maintenance record in path and body, should throw ResponseStatusException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 1L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = 2L,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<ResponseStatusException> {
            service.modifyMaintenanceRecord(vehicleId, maintenanceId, maintenanceRecordDTO)
        }
        Assertions.assertThat(exception.message).contains("ID mismatch between path and body")
        verify (exactly = 0) {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.findById(maintenanceId)
            maintenanceRepo.existsMaintenanceRecordsByIdAndVehicleId(maintenanceId, vehicleId)
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide maintenance record with scheduled date before request date, should throw ErrorDateException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 1, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<ErrorDateException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error in date, scheduled date is before request date or end date is before scheduled date")
        verify {
            vehicleRepo wasNot  Called
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide maintenance record with end date before scheduled date, should throw ErrorDateException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 1),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<ErrorDateException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error in date, scheduled date is before request date or end date is before scheduled date")
        verify {
            vehicleRepo wasNot  Called
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide maintenance record with scheduled date before request date AND end date before scheduled date, should throw ErrorDateException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 3, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 3, 1),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT && ASSERT
        val exception = assertFailsWith<ErrorDateException> {
            service.insertMaintenanceRecord(maintenanceRecordDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error in date, scheduled date is before request date or end date is before scheduled date")
        verify {
            vehicleRepo wasNot  Called
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide maintenance record with invalid vehicle id, should throw VehicleNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )
        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findById(vehicleId) } throws VehicleNotFoundException("Vehicle with ID $vehicleId not found")

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<VehicleNotFoundException> {
            service.modifyMaintenanceRecord(vehicleId, maintenanceId, maintenanceRecordDTO)
        }
        Assertions.assertThat(exception.message).contains("Vehicle with ID $vehicleId not found")
        verify (exactly = 1) {
            vehicleRepo.findById(vehicleId)
        }
        verify {
            maintenanceRepo wasNot Called
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide maintenance record with invalid maintenance record id, should throw MaintenanceRecordNotFoundException`() {
        // ARRANGE
        val car :CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val vehicleId : Long = 1L
        val vehicle : Vehicle = Vehicle(
            id = vehicleId,
            carModel = car,
            licensePlate = "AB123CD",
            vin = "111122223333444445",
            availability = "AVAILABLE",
            kilometersTravelled = 1200.00,
            pendingCleaning = false,
            pendingRepairs = false,
            minimumScore = 1
        )
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findById(vehicleId) } returns Optional.of(vehicle)
        every { maintenanceRepo.findById(maintenanceId) } throws MaintenanceRecordNotFoundException("Maintenance record with ID $maintenanceId not found")

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<MaintenanceRecordNotFoundException> {
            service.modifyMaintenanceRecord(vehicleId, maintenanceId, maintenanceRecordDTO)
        }
        Assertions.assertThat(exception.message).contains("Maintenance record with ID $maintenanceId not found")
        verifySequence {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.findById(maintenanceId)
        }
        verify (exactly = 0) {
            maintenanceRepo.save(any())
        }
    }

    @Test
    fun `modifyMaintenanceRecord - provide valid maintenance record id and valid vehicle id (but mismatching the maintenance record), should throw MismatchBetweenVehicleIdAndMaintenanceRecordId`() {
        // ARRANGE
        val car :CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val vehicleId : Long = 1L
        val vehicle : Vehicle = Vehicle(
            id = vehicleId,carModel = car,licensePlate = "AB123CD",vin = "111122223333444445",availability = "AVAILABLE",
            kilometersTravelled = 1200.00,pendingCleaning = false,pendingRepairs = false,minimumScore = 1
        )
        val dummyVehicleId : Long = 2L
        val dummyVehicle : Vehicle = Vehicle(
            id = dummyVehicleId,carModel = car,licensePlate = "AB123CD",vin = "111122223333444445",availability = "AVAILABLE",
            kilometersTravelled = 1200.00,pendingCleaning = false,pendingRepairs = false,minimumScore = 1
        )
        val maintenanceId : Long = 5L
        val maintenanceRecordDTO : MaintenanceRecordDTO = MaintenanceRecordDTO(
            id = maintenanceId,
            description = "some dummy description",
            scheduledMaintenanceDate = Date(2025, 4, 2),
            requestMaintenanceDate = Date(2025,3,25),
            status = Status.PENDING,
            endMaintenanceDate = Date(2025, 4, 4),
        )
        val maintenanceRecord :MaintenanceRecord = maintenanceRecordDTO.toEntity().apply {
            this.vehicle = dummyVehicle
        }

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.findById(vehicleId) } returns Optional.of(vehicle)
        every { maintenanceRepo.findById(maintenanceId) } returns Optional.of(maintenanceRecord)

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<MismatchBetweenVehicleIdAndMaintenanceRecordId> {
            service.modifyMaintenanceRecord(vehicleId, maintenanceId, maintenanceRecordDTO)
        }
        Assertions.assertThat(exception.message).contains(("Maintenance record does not belong to vehicle with ID $vehicleId"))
        verifySequence {
            vehicleRepo.findById(vehicleId)
            maintenanceRepo.findById(maintenanceId)
        }
        verify (exactly = 0) {
            maintenanceRepo.save(any())
        }
    }


    /**
     * deleteMaintenanceRecord
     */
    @Test
    fun `deleteMaintenanceRecord - provide valid vehicle id and valid maintenance record id, should delete the maintenance record`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val maintenanceId : Long = 5L

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        every { maintenanceRepo.existsMaintenanceRecordsByIdAndVehicleId(maintenanceId, vehicleId) } returns true

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { maintenanceRepo.deleteByIdAndVehicleId(vehicleId, maintenanceId) } returns Unit

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT
        service.deleteMaintenanceRecord(vehicleId, maintenanceId)

        // ASSERT
        verifySequence {
            maintenanceRepo.existsMaintenanceRecordsByIdAndVehicleId(maintenanceId, vehicleId)
            maintenanceRepo.deleteByIdAndVehicleId(vehicleId, maintenanceId)
        }
    }

    @Test
    fun `deleteMaintenanceRecord - provide INVALID vehicle id and valid maintenance record id (or vice versa, or both INVALID), should throw MaintenanceRecordNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 99L
        val maintenanceId : Long = 5L

        val maintenanceRepo : MaintenanceRepository = mockk<MaintenanceRepository>()
        every { maintenanceRepo.existsMaintenanceRecordsByIdAndVehicleId(maintenanceId, vehicleId) } throws MaintenanceRecordNotFoundException("Error: maintenance record with id $maintenanceId or vehicle with id $vehicleId not found")

        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        val service = MaintenanceServiceImpl(maintenanceRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<MaintenanceRecordNotFoundException> {
            service.deleteMaintenanceRecord(vehicleId, maintenanceId)
        }
        Assertions.assertThat(exception.message).contains("Error: maintenance record with id $maintenanceId or vehicle with id $vehicleId not found")
        verify (exactly = 1) {
            maintenanceRepo.existsMaintenanceRecordsByIdAndVehicleId(maintenanceId, vehicleId)
        }
        verify (exactly = 0) {
            maintenanceRepo.deleteByIdAndVehicleId(vehicleId, maintenanceId)
        }
    }
}