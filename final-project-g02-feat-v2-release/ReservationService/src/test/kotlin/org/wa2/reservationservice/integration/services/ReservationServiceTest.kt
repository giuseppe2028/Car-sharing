package org.wa2.reservationservice.integration.services

import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.dtos.CreateVehicleDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.CreateReservationDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.ModifyCurrentReservationDTO
import org.wa2.reservationservice.enums.ReservationStatus
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.ReservationNotFoundException
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.networkData.CreateOrderBody
import org.wa2.reservationservice.networkData.UserElegibilityResponse
import org.wa2.reservationservice.networkData.UserResponse
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.PastReservationRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.*
import java.sql.Date
import java.util.*
import java.util.logging.Logger
import kotlin.test.assertEquals

@SpringBootTest
@Transactional
@ActiveProfiles("test")
@TestPropertySource(properties = ["SKIP_PAYMENT_CALL=true"])
class ReservationServiceTest: IntegrationTest(){

    @MockBean
    lateinit var userServiceClientAdapter: UserServiceClientAdapter

//    @MockBean
//    lateinit var paymentServiceClientAdapter: PaymentServiceClientAdapter

    @Autowired
    private lateinit var reservationService: ReservationService

    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var carmodelService: CarModelService

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var reservationRepository: ActiveReservationRepository

    @Autowired
    private lateinit var pastReservationRepository: PastReservationRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    private val logger = Logger.getLogger(ReservationServiceTest::class.java.name)

    private val now = Date(System.currentTimeMillis())
    private val twoDaysLater = Date(now.time + 2 * 24 * 60 * 60 * 1000)
    private val fiveDaysLater = Date(now.time + 5 * 24 * 60 * 60 * 1000)

    private val sixDaysLater = Date(now.time + 6 * 24 * 60 * 60 * 1000)
    private val sevenDaysLater = Date(now.time + 7 * 24 * 60 * 60 * 1000)
    private val eightDaysLater = Date(now.time + 8 * 24 * 60 * 60 * 1000)
    private val nineDaysLater = Date(now.time + 9 * 24 * 60 * 60 * 1000)

    fun deleteCurrentReservation() {
        carmodelService.insertCarModel(createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)
        val created = vehicleService.insertReservation(createReservationDTO.copy(vehicleId = vehicle.id), vehicle.id).reservation

        reservationService.deleteCurrentReservation(userId = 1L, reservationId = created.id)
    }

    private val createReservationDTO = CreateReservationDTO(
        startDate = twoDaysLater,
        scheduledEndDate = fiveDaysLater,
        userId = 1L,
        vehicleId = 1L,
        pickupAddress = "Turin",
        pickoffAddress = "Turin",
        totalAmount = 10.0,
        billingAddress = "via roma 2",
        country = "IT",
        zipCode = "5456"
    )

    private val createReservationDTO1 = CreateReservationDTO(
        startDate = sixDaysLater,
        scheduledEndDate = sevenDaysLater,
        userId = 2L,
        vehicleId = 2L,
        pickupAddress = "Turin",
        pickoffAddress = "Turin",
        totalAmount = 10.0,
        billingAddress = "via roma 2",
        country = "IT",
        zipCode = "5456"
    )

    private val createVehicleDTO = CreateVehicleDTO(
        carModel = "Tesla",
        licensePlate = "asdfghjklasdfghjk",
        vin = "asdfghjklasdfghjk",
        availability = "AVAILABLE",
        minimumScore = 2,
        pastDefects = listOf(),
        kilometersTravelled = 300.2,
        pendingRepairs = false,
        pendingCleaning = false
    )

    private val createCarModelDTO = CarModelDTO(
        model = "Tesla",
        brand = "Tesla",
        modelYear = 2000,
        infotainmentOptions = listOf(),
        safetyFeatures = listOf(),
        id = 1,
        displacement = 100.0,
        transmission = "MANUAL",
        dailyPrice = 20.0,
        drivetrain = "FWD",
        engineType = "DIESEL",
        seats = 4,
        doors = 4,
        segment = "Segment",
        category = "SUV",
        airConditioning = false,
        luggageCapacity = 4
    )

    @BeforeEach
    fun setupBefore() {
        pastReservationRepository.deleteAll()
        reservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
        `when`(userServiceClientAdapter.getUserById(1L)).thenReturn(
            UserResponse(
                id = 1L,
                name = "Mario Rossi",
                mail = "MarioRossi@mail.com",
                reliabilityScore = 3,
                username = "Mario123",
                surname = "Rossi",
                drivingLicense = "AB123",
                birthdate = Date.valueOf("1998-11-23"),
                role = "CUSTOMER",
                numRentals = 2
            )
        )
        `when`(userServiceClientAdapter.getUserById(2L)).thenReturn(
            UserResponse(
                id = 2L,
                name = "Luigi Bianchi",
                mail = "LuigiBianchi@mail.com",
                reliabilityScore = 4,
                username = "Luigi123",
                surname = "Bianchi",
                drivingLicense = "CD456",
                birthdate = Date.valueOf("1995-05-10"),
                role = "CUSTOMER",
                numRentals = 1
            ))
        `when`(userServiceClientAdapter.getUserByUsername("Mario123")).thenReturn(
            UserResponse(
                id = 1L,
                name = "Mario Rossi",
                mail = "MarioRossi@mail.com",
                reliabilityScore = 3,
                username = "Mario123",
                surname = "Rossi",
                drivingLicense = "AB123",
                birthdate = Date.valueOf("1998-11-23"),
                role = "CUSTOMER",
                numRentals = 2
            )
        )
    }


    @Test
    fun `getCurrentReservations of a specific user - success`() {
        // Insert required data
        carmodelService.insertCarModel(createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)

        // Insert reservations
        val createdReservation = vehicleService.insertReservation(createReservationDTO.copy(vehicleId = vehicle.id), vehicle.id).reservation
        //vehicleService.insertReservation(createReservationDTO1.copy(vehicleId = vehicle.id), vehicle.id)

        // Get current reservations
        val reservations = reservationService.getCurrentReservations(userId = 1L, limit = 2, page = 0)
        val content = reservations.content.first()


        // Assertions
        assertEquals(1, reservations.totalElements)
        assertEquals(createdReservation.id, content.reservationId)
        assertEquals(createdReservation.pickoffAddress, content.pickoffAddress)
        assertEquals(createdReservation.pickupAddress, content.pickupAddress)
        assertEquals(createdReservation.userId, content.userId)
        assertEquals(createdReservation.startDate, content.startDate)
        assertEquals(createdReservation.releaseDate, content.releaseDate)
        assertEquals(createdReservation.vehicleId, content.vehicleId)
    }

    @Test
    fun `getCurrentReservations with invalid page throws exception`() {
        assertThrows<LimitPageNotValidException> {
            reservationService.getCurrentReservations(userId = 1L, limit = 2, page = -1)
        }
    }

    @Test
    fun `getSpecificReservation throws exception if not found`() {
        assertThrows<ReservationNotFoundException> {
            reservationService.getSpecificReservation(userId = 1L, reservationId = 99L)
        }
    }

    @Test
    fun `deleteCurrentReservation moves reservation to past`() {
        carmodelService.insertCarModel(createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)
        val created = vehicleService.insertReservation(createReservationDTO.copy(vehicleId = vehicle.id), vehicle.id).reservation

        reservationService.deleteCurrentReservation(userId = 1L, reservationId = created.id)

        val past = pastReservationRepository.findAll().first()
        assertEquals(ReservationStatus.DELETED, past.status)
        assertEquals(vehicle.id, past.vehicle?.id)
        assertEquals(0, reservationRepository.findAll().size)
    }

    @Test
    fun `patchCurrentSpecificReservation completes reservation and updates score`() {
        carmodelService.insertCarModel(createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)
        val created = vehicleService.insertReservation(createReservationDTO.copy(vehicleId = vehicle.id), vehicle.id).reservation

        `when`(userServiceClientAdapter.getEligibility(1L)).thenReturn(
            UserElegibilityResponse(
                id = 1L,
                reliabilityScore = 3,
                numRentals = 2
            )
        )

        val dto = ModifyCurrentReservationDTO(
            vehicleEvaluation = 4,
            vehicleEvaluationDescription = "Great car"
        )

        val past = reservationService.patchCurrentSpecificReservation(1L, created.id, dto)

        assertEquals(4, past.vehicleEvaluation)
        assertEquals("Great car", past.evaluationDescription)
        assertEquals(ReservationStatus.COMPLETED, past.status)
    }


    @Test
    fun `getPastReservation returns expected data`() {
        deleteCurrentReservation()
        val past = pastReservationRepository.findAll().first()

        val fetched = reservationService.getPastReservation(past.id, 1L)

        assertEquals(past.id, fetched.id)
        assertEquals(past.pickupAddress, fetched.pickupAddress)
    }

    @Test
    fun `getPastReservations returns filtered results`() {
        deleteCurrentReservation()
        val page = reservationService.getPastReservations(1L, 10, 0, null, null, "Turin", "Turin", null, null)

        assertEquals(1, page.totalElements)
    }

    @Test
    fun `getPastReservationsAdmin returns result with username filter`() {
        deleteCurrentReservation()
        val page = reservationService.getPastReservationsAdmin(
            10, 0, "Mario123", null, null, null, null, null, null, null
        )

        assertEquals(1, page.totalElements)
    }

    @Test
    fun `getCurrentReservationsAdmin returns filtered reservations`() {
        carmodelService.insertCarModel(createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)
        vehicleService.insertReservation(createReservationDTO.copy(vehicleId = vehicle.id), vehicle.id)

        val page = reservationService.getCurrentReservationsAdmin(10, 0, "Mario123", "Tesla", null, null, null, null, null, null)

        assertEquals(1, page.totalElements)
    }

    @Test
    fun `putCurrentReservation updates reservation details`() {
        carmodelService.insertCarModel(createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)
        val created = vehicleService.insertReservation(createReservationDTO.copy(vehicleId = vehicle.id), vehicle.id).reservation

        val newDTO = createReservationDTO.copy(
            startDate = eightDaysLater,
            scheduledEndDate = nineDaysLater,
            vehicleId = vehicle.id,
            userId = 1L,
            pickupAddress = "Changed",
            pickoffAddress = "Changed"
        )

        val updated = reservationService.putCurrentReservation(1L, created.id, newDTO)

        assertEquals("Changed", updated.pickoffAddress)
        assertEquals("Changed", updated.pickupAddress)
    }
}
