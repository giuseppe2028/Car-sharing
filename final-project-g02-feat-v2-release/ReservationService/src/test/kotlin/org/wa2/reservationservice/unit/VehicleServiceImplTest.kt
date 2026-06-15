
package org.wa2.reservationservice.unit

import io.mockk.*
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.*
import org.springframework.data.domain.*
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.dtos.ReservationDTOs.toEntity
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.PaymentServiceClientAdapter
import org.wa2.reservationservice.services.UserServiceClientAdapter
import org.wa2.reservationservice.services.VehicleServiceImpl
import org.wa2.reservationservice.unit.util.*
//import org.wa2.reservationservice.utils.MicroserviceCommunication

internal class VehicleServiceImplTest {

    private lateinit var vehicleRepositoryMock: VehicleRepository
    private lateinit var carModelRepositoryMock: CarModelRepository
    private lateinit var reservationRepositoryMock: ActiveReservationRepository
    private lateinit var vehicleService: VehicleServiceImpl
    private lateinit var userServiceClientMock: UserServiceClientAdapter
    private lateinit var paymentServiceMock: PaymentServiceClientAdapter
    private val vehicleId = 1L
    private val page = 0
    private val limit = 10

    @BeforeEach
    fun setup() {
        vehicleRepositoryMock = mockk()
        carModelRepositoryMock = mockk()
        reservationRepositoryMock = mockk()
        userServiceClientMock = mockk(relaxed = true)
        paymentServiceMock = mockk(relaxed = true)
        vehicleService = VehicleServiceImpl(
            vehicleRepositoryMock,
            carModelRepositoryMock,
            reservationRepositoryMock,
            paymentServiceMock,
            userServiceClientMock,
            skipPaymentCall = true
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `getAllVehicles - should return paginated vehicles`() {
        val vehicle = createTestVehicle()
        val pageResult = PageImpl(listOf(vehicle))

        every {
            vehicleRepositoryMock.findAll(any(), PageRequest.of(page, limit))
        } returns pageResult

        val result = vehicleService.getAllVehicles(limit, page, null, null, null, null)

        assertEquals(1, result.totalElements)
        assertEquals(vehicle.id, result.content.first().id)

        verify {
            vehicleRepositoryMock.findAll(
                any<Specification<Vehicle>>(),
                PageRequest.of(page, limit)
            )
        }
    }

    @Test
    fun `getAllVehicles - should return empty paginated vehicles`() {
        val emptyPageResult = PageImpl<Vehicle>(emptyList())

        every {
            vehicleRepositoryMock.findAll(any(), PageRequest.of(page, limit))
        } returns emptyPageResult

        val result = vehicleService.getAllVehicles(limit, page, null, null, null, null)

        assertEquals(0, result.totalElements)
        assertTrue(result.content.isEmpty())

        verify {
            vehicleRepositoryMock.findAll(
                any<Specification<Vehicle>>(),
                PageRequest.of(page, limit)
            )
        }
    }

    @Test
    fun `getVehicle - should return vehicleDTO`() {
        val vehicle = createTestVehicle()

        every { vehicleRepositoryMock.findVehicleById(vehicleId) } returns vehicle

        val result = vehicleService.getVehicle(vehicleId)

        assertEquals(vehicle.id, result.id)
        assertEquals(vehicle.licensePlate, result.licensePlate)

        verify { vehicleRepositoryMock.findVehicleById(vehicleId) }
    }

    @Test
    fun `getVehicle - non-existing vehicle, should throw exception`() {
        every { vehicleRepositoryMock.findVehicleById(vehicleId) } returns null

        val ex = assertThrows(VehicleNotFoundException::class.java) {
            vehicleService.getVehicle(vehicleId)
        }

        assertEquals("Error: Vehicle with id $vehicleId not found", ex.message)

        verify { vehicleRepositoryMock.findVehicleById(vehicleId) }
    }

    @Test
    fun `insertVehicle - valid vehicle should be saved and returned`() {
        val createDTO = createTestCreateVehicleDTO()
        val carModel = createTestCarModel()
        val vehicle = createTestVehicle()

        every { vehicleRepositoryMock.existsByLicensePlate(createDTO.licensePlate) } returns false
        every { vehicleRepositoryMock.existsByVin(createDTO.vin) } returns false
        every { carModelRepositoryMock.findCarModelByModel(createDTO.carModel) } returns carModel
        every { vehicleRepositoryMock.save(any()) } returns vehicle

        val result = vehicleService.insertVehicle(createDTO)

        assertEquals(vehicle.licensePlate, result.licensePlate)
        verifySequence {
            vehicleRepositoryMock.existsByLicensePlate(createDTO.licensePlate)
            vehicleRepositoryMock.existsByVin(createDTO.vin)
            carModelRepositoryMock.findCarModelByModel(createDTO.carModel)
            vehicleRepositoryMock.save(any())
        }
    }

    @Test
    fun `insertVehicle - license plate already exists should throw DuplicateVehicleException`() {
        val createDTO = createTestCreateVehicleDTO()

        every { vehicleRepositoryMock.existsByLicensePlate(createDTO.licensePlate) } returns true

        val ex = assertThrows(DuplicateVehicleException::class.java) {
            vehicleService.insertVehicle(createDTO)
        }

        assertTrue(ex.message!!.contains("licensePlate"))
    }

    @Test
    fun `insertVehicle - vin already exists should throw DuplicateVehicleException`() {
        val createDTO = createTestCreateVehicleDTO()

        every { vehicleRepositoryMock.existsByLicensePlate(createDTO.licensePlate) } returns false
        every { vehicleRepositoryMock.existsByVin(createDTO.vin) } returns true

        val ex = assertThrows(DuplicateVehicleException::class.java) {
            vehicleService.insertVehicle(createDTO)
        }

        assertTrue(ex.message!!.contains("vin"))
    }

    @Test
    fun `insertVehicle - car model not found should throw CarModelNotFoundException`() {
        val createDTO = createTestCreateVehicleDTO()

        every { vehicleRepositoryMock.existsByLicensePlate(createDTO.licensePlate) } returns false
        every { vehicleRepositoryMock.existsByVin(createDTO.vin) } returns false
        every { carModelRepositoryMock.findCarModelByModel(createDTO.carModel) } returns null

        val ex = assertThrows(CarModelNotFoundException::class.java) {
            vehicleService.insertVehicle(createDTO)
        }

        assertTrue(ex.message!!.contains("CarModel"))
    }

    @Test
    fun `modifyVehicle - valid input should update and return vehicle`() {
        val existingVehicle = createTestVehicle()
        val carModel = createTestCarModel()
        val modifyDTO = existingVehicle.toModifyVehicleDTO().copy(
            availability = Availability.RENTED.toString(),
            kilometersTravelled = 1200.0
        )

        // Mocking repository calls
        every { vehicleRepositoryMock.findVehicleById(existingVehicle.id) } returns existingVehicle
        every { carModelRepositoryMock.findCarModelByModel(modifyDTO.carModel) } returns carModel

        // Instead of copy(), manually updating the fields
        val updatedVehicle = existingVehicle.apply {
            this.availability = Availability.RENTED.toString()
            this.kilometersTravelled = 1200.0
        }


        every { vehicleRepositoryMock.save(any()) } returns updatedVehicle

        // Call the service method
        val result = vehicleService.modifyVehicle(modifyDTO, existingVehicle.id)

        // Assertions
        assertEquals(modifyDTO.availability, result.availability)
        assertEquals(modifyDTO.kilometersTravelled, result.kilometersTravelled)
    }

    @Test
    fun `modifyVehicle - mismatched ID should throw exception`() {
        val modifyDTO = createTestModifyVehicleDTO().copy(id = 100)

        val ex = assertThrows(ResponseStatusException::class.java) {
            vehicleService.modifyVehicle(modifyDTO, 999)
        }

        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `modifyVehicle - vehicle not found should throw VehicleNotFoundException`() {
        val modifyDTO = createTestModifyVehicleDTO()

        every { vehicleRepositoryMock.findVehicleById(modifyDTO.id) } returns null

        val ex = assertThrows(VehicleNotFoundException::class.java) {
            vehicleService.modifyVehicle(modifyDTO, modifyDTO.id)
        }

        assertTrue(ex.message!!.contains("not found"))
    }

    @Test
    fun `modifyVehicle - car model not found should throw CarModelNotFoundException`() {
        val existingVehicle = createTestVehicle()
        val modifyDTO = existingVehicle.toModifyVehicleDTO()

        every { vehicleRepositoryMock.findVehicleById(existingVehicle.id) } returns existingVehicle
        every { carModelRepositoryMock.findCarModelByModel(modifyDTO.carModel) } returns null

        val ex = assertThrows(CarModelNotFoundException::class.java) {
            vehicleService.modifyVehicle(modifyDTO, existingVehicle.id)
        }

        assertTrue(ex.message!!.contains("CarModel"))
    }

    @Test
    fun `modifyVehicle - modifying forbidden fields should throw ForbiddenResourceVehicleException`() {
        val existingVehicle = createTestVehicle()
        val carModel = createTestCarModel()

        val modifyDTO = existingVehicle.toModifyVehicleDTO().copy(
            licensePlate = "NEWPLATE" // modificando un campo non permesso
        )

        every { vehicleRepositoryMock.findVehicleById(existingVehicle.id) } returns existingVehicle
        every { carModelRepositoryMock.findCarModelByModel(modifyDTO.carModel) } returns carModel

        val ex = assertThrows(ForbiddenResourceVehicleException::class.java) {
            vehicleService.modifyVehicle(modifyDTO, existingVehicle.id)
        }

        assertTrue(ex.message!!.contains("not allowed"))
    }

    @Test
    fun `deleteVehicle - should delete vehicle successfully`() {
        val vehicleId = 1L
        val vehicle = createTestVehicle()

        // Mocking repository calls
        every { vehicleRepositoryMock.existsById(vehicleId) } returns true
        every { vehicleRepositoryMock.deleteById(vehicleId) } just Runs
        every { reservationRepositoryMock.existsByVehicleId(vehicleId) } returns false
        // Call the service method
        vehicleService.deleteVehicle(vehicleId)

        // Verifications
        verify { vehicleRepositoryMock.existsById(vehicleId) }
        verify { vehicleRepositoryMock.deleteById(vehicleId) }
    }

    @Test
    fun `deleteVehicle - should throw exception when vehicle does not exist`() {
        val vehicleId = 1L

        // Mocking repository to return false indicating the vehicle doesn't exist
        every { vehicleRepositoryMock.existsById(vehicleId) } returns false

        // Call the service method and assert that the exception is thrown
        val exception = assertThrows<VehicleNotFoundException> {
            vehicleService.deleteVehicle(vehicleId)
        }

        assertEquals("Error: Vehicle with id $vehicleId not found", exception.message)

        // Verifications
        verify { vehicleRepositoryMock.existsById(vehicleId) }
        verify(exactly = 0) { vehicleRepositoryMock.deleteById(vehicleId) }
    }

    @Test
    fun `insertReservation - valid reservation should be saved and returned`() {
        val vehicleId = 1L
        val userId = 42L
        val vehicle = createTestVehicle()
        val reservation = createTestReservationDTO(vehicleId = vehicleId, userId = userId)
        val userResponse = createTestUserResponse()


        every { userServiceClientMock.getUserById(userId) } returns userResponse
        every { vehicleRepositoryMock.findVehicleById(vehicleId) } returns vehicle
        every {
            reservationRepositoryMock.findOverlappingReservations(
                vehicleId, reservation.startDate, reservation.scheduledEndDate, 0L
            )
        } returns false
        every { reservationRepositoryMock.save(any()) } returns reservation.toEntity(vehicle)

        val result = vehicleService.insertReservation(reservation, vehicleId).reservation

        assertEquals(vehicleId, result.vehicleId)
        assertEquals(userId, result.userId)

        verify { reservationRepositoryMock.save(any()) }
        verify { userServiceClientMock.getUserById(userId) }
    }

    @Test
    fun `insertReservation - should throw when user not found`() {
        val vehicleId = 1L
        val userId = 42L
        val reservation = createTestReservationDTO(vehicleId = vehicleId, userId = userId)
        val vehicle = createTestVehicle()

        every { userServiceClientMock.getUserById(userId) } returns null
        every { vehicleRepositoryMock.findVehicleById(vehicleId) } returns vehicle

        assertThrows<UserNotFoundException> {
            vehicleService.insertReservation(reservation, vehicleId)
        }

    }

    @Test
    fun `insertReservation - should throw when vehicle not found`() {
        val vehicleId = 1L
        val userId = 42L
        val reservation = createTestReservationDTO(vehicleId = vehicleId, userId = userId)

        every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()
        every { vehicleRepositoryMock.findVehicleById(vehicleId) } returns null

        assertThrows<VehicleNotFoundException> {
            vehicleService.insertReservation(reservation, vehicleId)
        }

    }

    @Test
    fun `insertReservation - should throw when overlapping reservation exists`() {
        val vehicleId = 1L
        val userId = 42L
        val reservation = createTestReservationDTO(vehicleId = vehicleId, userId = userId)
        val vehicle = createTestVehicle()

        every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()
        every { vehicleRepositoryMock.findVehicleById(vehicleId) } returns vehicle
        every {
            reservationRepositoryMock.findOverlappingReservations(
                vehicleId, reservation.startDate, reservation.scheduledEndDate,0L
            )
        } returns true

        assertThrows<OverlapDateReservationException> {
            vehicleService.insertReservation(reservation, vehicleId)
        }

    }




}

