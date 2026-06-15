package org.wa2.reservationservice.integration.services

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.dtos.ReservationDTOs.CreateReservationDTO
import org.wa2.reservationservice.enums.VehicleNotesSortField
import org.wa2.reservationservice.enums.VehicleSortField
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.networkData.CreateOrderBody
import org.wa2.reservationservice.networkData.UserResponse
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.*
import java.sql.Date
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest
@jakarta.transaction.Transactional
@ActiveProfiles("test")
@TestPropertySource(properties = ["SKIP_PAYMENT_CALL=true"])
class VehicleServiceTest : IntegrationTest() {

    @MockBean
    lateinit var userServiceClientAdapter: UserServiceClientAdapter

    @Autowired
    private lateinit var carmodelService: CarModelService

    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var reservationRepository: ActiveReservationRepository

    @BeforeEach
    fun setupdBefore(){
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

        reservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }
//
//    @AfterEach
//    fun cleanAfter(){
//        reservationRepository.deleteAll()
//        vehicleRepository.deleteAll()
//        carModelRepository.deleteAll()
//    }

    val createVehicleDTO = CreateVehicleDTO(
        carModel = "Tesla",
        licensePlate = "asdfghjklasdfghjk",
        vin = "asdfghjklasdfghjk",
        availability = "AVAILABLE",
        minimumScore = 2,
        pastDefects = listOf(),
        kilometersTravelled = 300.2,
        pendingRepairs = false,
        pendingCleaning = false,
    )

    val createCarModelDTO = CarModelDTO(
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


    @Test
    fun `getAllVehicles returns Vehicle list`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val vehicle = vehicleService.insertVehicle(createVehicleDTO)

        val res = vehicleService.getAllVehicles(
            limit = 2,
            page = 0,
            availability = null,
            kilometersTravelled = null,
            sort = null,
            order = null
        )
        val content = res.content.first()

        assertEquals(1, res.numberOfElements)
        assertEquals(createVehicleDTO.vin,content.vin)
        assertEquals(createVehicleDTO.carModel,content.carModel)
        assertEquals(createVehicleDTO.kilometersTravelled,content.kilometersTravelled)

    }

    @Test
    fun `getAllVehicles - ValueOutOfRangeException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<ValueOutOfRangeException> {
            vehicleService.getAllVehicles(
                limit = 2,
                page = 0,
                availability = null,
                kilometersTravelled = -2.0,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `getAllVehicles - LimitPageNotValidException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<LimitPageNotValidException> {
            vehicleService.getAllVehicles(
                limit = 0,
                page = 0,
                availability = null,
                kilometersTravelled = 60.0,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `getAllVehicles - SortNotValidException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<SortNotValidException> {
            vehicleService.getAllVehicles(
                1, 0,
                availability = null,
                kilometersTravelled = 60.0,
                sort =  VehicleSortField.KILOMETERS_TRAVELED,
                order = "a"
            )
        }
    }

        @Test
        fun `getVehicle returns Vehicle`() {

            val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
            val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
            val createVehicleDTOReturn2 = vehicleService.insertVehicle(createVehicleDTO.apply {  licensePlate = "asdfghjklasdfghja";vin = "asdfghjalasdfghjk"})

            val res = vehicleService.getVehicle(createVehicleDTOReturn.id)

            assertEquals(createVehicleDTOReturn.vin,res.vin)
            assertEquals(createVehicleDTOReturn.carModel,res.carModel)
            assertEquals(createVehicleDTOReturn.licensePlate,res.licensePlate)

        }

        @Test
        fun `getVehicle - VehicleNotFoundException`() {

            val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
            val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

            assertThrows<VehicleNotFoundException> {
                vehicleService.getVehicle(99L)
            }
        }


         @Test
         fun `insertVehicle - success`() {

             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
             val createVehicleDTOReturn2 = vehicleService.insertVehicle(createVehicleDTO.apply {  licensePlate = "asdfghjklasdfghja";vin = "asdfghjalasdfghjk"})

             assertEquals(createVehicleDTOReturn.vin,createVehicleDTOReturn.vin)
             assertEquals(createVehicleDTOReturn.carModel,createVehicleDTOReturn.carModel)
             assertEquals(createVehicleDTOReturn.licensePlate,createVehicleDTOReturn.licensePlate)

         }

         @Test
         fun `insertVehicle- DuplicateVehicleException`() {

             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

             assertThrows<DuplicateVehicleException> {
                 val createVehicleDTOReturn2 = vehicleService.insertVehicle(createVehicleDTO)
             }
         }

         @Test
         fun `insertVehicle - CarModelNotFoundException`() {

             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

             assertThrows<CarModelNotFoundException> {
                 val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO.apply { licensePlate = "asdfgdjklasdfghjk"; vin = "assfghjklasdfghjk"; carModel = "Notexists" })
             }
         }

         @Test
         fun `modify - success`() {

             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
             val modifyVehicleDTO = ModifyVehicleDTO(
                 carModel = createCarModel.model,
                 pendingCleaning = false,
                 pendingRepairs = true,
                 licensePlate = "asdfghjklasdfghjk",
                 vin = "asdfghjklasdfghjk",
                 availability = "AVAILABLE",
                 kilometersTravelled = 12000.5,
                 minimumScore = 4,
                 id = createVehicleDTOReturn.id
             )
             val modifyVehicle = vehicleService.modifyVehicle(modifyVehicleDTO,createVehicleDTOReturn.id)

             assertEquals(modifyVehicleDTO.vin,modifyVehicle.vin)
             assertEquals(modifyVehicleDTO.carModel,modifyVehicle.carModel)
             assertEquals(modifyVehicleDTO.licensePlate,modifyVehicle.licensePlate)
         }

         @Test
         fun `modify - ResponseStatusException`() {

             val modifyVehicleDTO = ModifyVehicleDTO(
                 carModel = "Tesla Model X",
                 licensePlate = "ABC123XYZ45678901",
                 pendingCleaning = false,
                 pendingRepairs = true,
                 vin = "5YJXCDE22HF068739",
                 availability = "AVAILABLE",
                 kilometersTravelled = 12000.5,
                 minimumScore = 4,
                 id = 41L
             )
             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

             assertThrows<ResponseStatusException> {
                 vehicleService.modifyVehicle(modifyVehicleDTO,createVehicleDTOReturn.id)
             }
         }

         @Test
         fun `modify - VehicleNotFoundException`() {

             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
             val modifyVehicleDTO = ModifyVehicleDTO(
                 carModel = createCarModel.model,
                 licensePlate = "ABC123XYZ45678901",
                 pendingCleaning = false,
                 pendingRepairs = true,
                 vin = "5YJXCDE22HF068739",
                 availability = "AVAILABLE",
                 kilometersTravelled = 12000.5,
                 minimumScore = 4,
                 id = createVehicleDTOReturn.id +1
             )
             assertThrows<VehicleNotFoundException> {
                 vehicleService.modifyVehicle(modifyVehicleDTO,createVehicleDTOReturn.id+1)
             }
         }

         @Test
         fun `modify - CarModelNotFoundException`() {

             val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
             val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
             val modifyVehicleDTO = ModifyVehicleDTO(
                 carModel = createCarModel.model,
                 licensePlate = "ABC123XYZ45678901",
                 pendingCleaning = false,
                 pendingRepairs = true,
                 vin = "5YJXCDE22HF068739",
                 availability = "AVAILABLE",
                 kilometersTravelled = 12000.5,
                 minimumScore = 4,
                 id = createVehicleDTOReturn.id
             )
             assertThrows<CarModelNotFoundException> {
                 vehicleService.modifyVehicle(modifyVehicleDTO.apply { carModel="not exixts" },createVehicleDTOReturn.id)
             }
         }

          @Test
          fun `delete - succes`() {

              val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
              val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

              vehicleService.deleteVehicle(createVehicleDTOReturn.id)

          }

          @Test
          fun `delete - VehicleNotFoundException`() {

              val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
              val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

              assertThrows<VehicleNotFoundException> {
                  vehicleService.deleteVehicle(createVehicleDTOReturn.id+1)
              }
          }

    @Test
    fun `insertReservation - success`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createReservationDTO = CreateReservationDTO(
            startDate = Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000),
            scheduledEndDate = Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000),
            pickupAddress = "Via Roma 10, Milano",
            pickoffAddress = "Piazza Duomo, Milano",
            userId = 1L,
            vehicleId = createVehicleDTOReturn.id,
            totalAmount = 10.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )


        val res = vehicleService.insertReservation(createReservationDTO,createReservationDTO.vehicleId).reservation

        assertEquals(createReservationDTO.vehicleId,res.vehicleId)
        assertEquals(createReservationDTO.startDate,res.startDate)
        assertEquals(createReservationDTO.pickupAddress,res.pickupAddress)
    }

    @Test
    fun `insertReservation - MismatchVehicleException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createReservationDTO = CreateReservationDTO(
            startDate = Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000),
            scheduledEndDate = Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000),
            pickupAddress = "Via Roma 10, Milano",
            pickoffAddress = "Piazza Duomo, Milano",
            userId = 1L,
            vehicleId = createVehicleDTOReturn.id,
            totalAmount = 10.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        assertThrows<MismatchVehicleException> {
            val res = vehicleService.insertReservation(createReservationDTO,createReservationDTO.vehicleId+1)
        }

    }

    @Test
    fun `insertReservation - ErrorDateReservationException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createReservationDTO = CreateReservationDTO(
            startDate = Date(System.currentTimeMillis() + 10 * 24 * 60 * 60 * 1000),
            scheduledEndDate = Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000),
            pickupAddress = "Via Roma 10, Milano",
            pickoffAddress = "Piazza Duomo, Milano",
            userId = 1L,
            vehicleId = createVehicleDTOReturn.id,
            totalAmount = 10.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        assertThrows<ErrorDateReservationException> {
            val res = vehicleService.insertReservation(createReservationDTO,createReservationDTO.vehicleId)
        }

    }

    @Test
    fun `insertReservation - UserNotFoundException`() {

        `when`(userServiceClientAdapter.getUserById(2L)).thenReturn(
            null
        )

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createReservationDTO = CreateReservationDTO(
            startDate = Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000),
            scheduledEndDate = Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000),
            pickupAddress = "Via Roma 10, Milano",
            pickoffAddress = "Piazza Duomo, Milano",
            userId = 2L,
            vehicleId = createVehicleDTOReturn.id,
            totalAmount = 10.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        assertThrows<UserNotFoundException> {
            val res = vehicleService.insertReservation(createReservationDTO,createReservationDTO.vehicleId)
        }

    }

    @Test
    fun `insertReservation - VehicleNotFoundException`() {


        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createReservationDTO = CreateReservationDTO(
            startDate = Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000),
            scheduledEndDate = Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000),
            pickupAddress = "Via Roma 10, Milano",
            pickoffAddress = "Piazza Duomo, Milano",
            userId = 1L,
            totalAmount = 10.0,
            vehicleId = -100L,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        assertThrows<VehicleNotFoundException> {
            val res = vehicleService.insertReservation(createReservationDTO,-100L)
        }

    }

    @Test
    fun `insertReservation - ReliabilityScoreTooLowException`() {


        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO.apply { minimumScore = 5 })
        val createReservationDTO = CreateReservationDTO(
            startDate = Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000),
            scheduledEndDate = Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000),
            pickupAddress = "Via Roma 10, Milano",
            pickoffAddress = "Piazza Duomo, Milano",
            userId = 1L,
            vehicleId = createVehicleDTOReturn.id,
            totalAmount = 10.0,
            billingAddress = "via roma 2",
            country = "IT",
            zipCode = "5456"
        )

        assertThrows<ReliabilityScoreTooLowException> {
            vehicleService.insertReservation(createReservationDTO,createReservationDTO.vehicleId)
        }

    }




}