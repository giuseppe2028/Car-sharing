
package org.wa2.reservationservice.unit

import io.mockk.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.ReservationNotFoundException
import org.wa2.reservationservice.exceptions.SortNotValidException
import org.wa2.reservationservice.exceptions.UserNotFoundException
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.PastReservationRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.PaymentServiceClientAdapter
import org.wa2.reservationservice.services.ReservationServiceImpl
import org.wa2.reservationservice.services.UserServiceClientAdapter
import org.wa2.reservationservice.unit.util.createTestActiveReservationModel
import org.wa2.reservationservice.unit.util.createTestPastReservationModel
import org.wa2.reservationservice.unit.util.createTestUserResponse
import org.wa2.reservationservice.unit.util.createTestVehicle
import org.wa2.reservationservice.utils.ReservationSortField
import java.util.*


internal class ReservationServiceImplTest {

 private lateinit var activeReservationRepositoryMock: ActiveReservationRepository
 private lateinit var pastReservationRepositoryMock: PastReservationRepository
 private lateinit var vehicleRepositoryMock: VehicleRepository
 private lateinit var userServiceClientMock: UserServiceClientAdapter
 private lateinit var paymentServiceClientAdapter: PaymentServiceClientAdapter
 private lateinit var reservationService: ReservationServiceImpl

 private val reservationId = 1L
 private val userId = 1L
 private val page = 0
 private val limit = 10
 private val vehicleId = 1L
 @BeforeEach
 fun setup() {
  activeReservationRepositoryMock = mockk()
  pastReservationRepositoryMock = mockk()
  vehicleRepositoryMock = mockk()
  userServiceClientMock = mockk(relaxed = true)
  paymentServiceClientAdapter = mockk(relaxed = true)

  reservationService = ReservationServiceImpl(
      activeReservationRepositoryMock,
      pastReservationRepositoryMock,
      vehicleRepositoryMock,
      userServiceClientMock,
     paymentServiceClientAdapter
  )

 }

 @AfterEach
 fun teardown() {
  unmockkAll()
 }

 @Test
 fun `getCurrentReservations - should return current reservations`() {

  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every { activeReservationRepositoryMock.findAllByUserId(userId, PageRequest.of(page, limit)) } answers {
   PageImpl(listOf(reservation))
  }


  val result: Page<GetCurrentReservationsDTO> = reservationService.getCurrentReservations(userId, limit, page)
  val content = result.content.first()

  assertEquals(1, result.totalElements)
  assertEquals(reservation.userId, content.userId)
  assertEquals(reservation.vehicle.id, content.vehicleId)
  assertEquals(reservation.scheduledEndDate, content.scheduledEndDate)
  assertEquals(reservation.startDate, content.startDate)
  assertEquals(reservation.pickupAddress, content.pickupAddress)
  assertEquals(reservation.pickoffAddress, content.pickoffAddress)
  assertEquals(reservation.releaseDate, content.releaseDate)

  verifySequence {
   userServiceClientMock.getUserById(userId)
   activeReservationRepositoryMock.findAllByUserId(userId, PageRequest.of(page, limit))
  }
 }

 @Test
 fun `getCurrentReservations - provide non-existing user id, should throw UserNotFoundException`() {

  every { userServiceClientMock.getUserById(any()) } returns null


  val ex = assertThrows(UserNotFoundException::class.java) {
   reservationService.getCurrentReservations(userId = 99L, limit = 10, page = 0)
  }
  assertEquals("User not found", ex.message)

 }


 @Test
 fun `getCurrentReservations - provide limit and page errors, should throw LimitPageNotValidException`() {

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()


  val ex = assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getCurrentReservations(userId = 99L, limit = -10, page = 0)
  }
  assertEquals("Limit or page must be greater than zero", ex.message)
 }

 @Test
 fun `getCurrentReservations - provide limit and page errors, limit = 0, should throw LimitPageNotValidException`() {

  val ex = assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getCurrentReservations(userId = 99L, limit = 0, page = 0)
  }
  assertEquals("Limit or page must be greater than zero", ex.message)

  verify {
   activeReservationRepositoryMock wasNot Called
  }
 }

 @Test
 fun `getCurrentReservations - provide limit and page errors, page less than 0, should throw LimitPageNotValidException`() {

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()


  val ex = assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getCurrentReservations(userId = 99L, limit = 2, page = -10)
  }
  assertEquals("Limit or page must be greater than zero", ex.message)
 }

 @Test
 fun `getCurrentReservations - provide limit and page errors, both limit and page less than 0, should throw LimitPageNotValidException`() {

  every {userServiceClientMock.getUserById(userId) } returns createTestUserResponse()


  val ex = assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getCurrentReservations(userId = 99L, limit = -2, page = -10)
  }
  assertEquals("Limit or page must be greater than zero", ex.message)
 }

 @Test
 fun `getCurrentReservations - both reservations and limit invalid, should throw LimitPageNotValidException `() {

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()
  every { userServiceClientMock.getUserById(any()) } returns null


  val ex = assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getCurrentReservations(userId = 99L, limit = -2, page = -10)
  }
  assertEquals("Limit or page must be greater than zero", ex.message)
 }


 @Test
 fun `getSpecificReservation - it should return the specific reservation`() {

  val reservation = createTestActiveReservationModel()

  every {userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every { activeReservationRepositoryMock.findActiveReservationModelByUserIdAndId(userId, reservation.id) } answers {
   reservation
  }


  val result: GetCurrentReservationDTO = reservationService.getSpecificReservation(userId, reservation.id)


  assertEquals(reservation.userId, result.userId)
  assertEquals(reservation.vehicle.id, result.vehicleId)
  assertEquals(reservation.scheduledEndDate, result.scheduledEndDate)
  assertEquals(reservation.startDate, result.startDate)
  assertEquals(reservation.pickupAddress, result.pickupAddress)
  assertEquals(reservation.pickoffAddress, result.pickoffAddress)
  assertEquals(reservation.releaseDate, result.releaseDate)
 }

 @Test
 fun `getSpecificReservation - it should throw UserNotFoundException`() {

  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserById(any()) } returns null

  every { activeReservationRepositoryMock.findActiveReservationModelByUserIdAndId(userId, reservation.id) } answers {
   reservation
  }

  val ex = assertThrows(UserNotFoundException::class.java) {
   reservationService.getSpecificReservation(userId = 99L, reservation.id)
  }
  assertEquals("User not found", ex.message)
 }

 @Test
 fun `getSpecificReservation - it should throw ReservationNotFoundException`() {

  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserById(any()) } returns createTestUserResponse()

  every { activeReservationRepositoryMock.findActiveReservationModelByUserIdAndId(any(), any()) } answers {
   null
  }

  val ex = assertThrows(ReservationNotFoundException::class.java) {
   reservationService.getSpecificReservation(userId = 99L, reservationId = 99L)
  }
  assertEquals("Reservation not found", ex.message)
 }


 @Test
 fun `deleteCurrentReservation - it should delete the current reservation`() {
  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every {
   activeReservationRepositoryMock.findByIdAndUserId(reservationId, userId)
  } returns reservation

  every { pastReservationRepositoryMock.save(any()) } returns mockk()

  every { activeReservationRepositoryMock.deleteActiveReservationModelById(reservationId) } just Runs

  reservationService.deleteCurrentReservation(userId, reservationId)

  verify(exactly = 1) {userServiceClientMock.getUserById(userId) }
  verify(exactly = 1) { activeReservationRepositoryMock.findByIdAndUserId(reservationId, userId) }
  verify(exactly = 1) { pastReservationRepositoryMock.save(any()) }
  verify(exactly = 1) { activeReservationRepositoryMock.deleteActiveReservationModelById(reservationId) }
  verifySequence {
   userServiceClientMock.getUserById(userId)
   activeReservationRepositoryMock.findByIdAndUserId(reservationId, userId)
   pastReservationRepositoryMock.save(any())
   activeReservationRepositoryMock.deleteActiveReservationModelById(reservationId)
  }

 }

 @Test
 fun `deleteCurrentReservation - it should throw UserNotFoundException`() {


  every { userServiceClientMock.getUserById(userId) } returns null

  val res = assertThrows(UserNotFoundException::class.java) {
   reservationService.deleteCurrentReservation(userId, reservationId)
  }


  assertEquals("User not found", res.message)

  verify {
   pastReservationRepositoryMock wasNot called
   activeReservationRepositoryMock wasNot called
  }
  verify(exactly = 1) {
   userServiceClientMock.getUserById(userId)
  }

 }

 @Test
 fun `deleteCurrentReservation - it should throw ReservationNotFoundException`() {


  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every { activeReservationRepositoryMock.findByIdAndUserId(reservationId, userId) } returns null

  val res = assertThrows(ReservationNotFoundException::class.java) {
   reservationService.deleteCurrentReservation(userId, reservationId)
  }


  assertEquals("Reservation not found", res.message)

  verify {
   pastReservationRepositoryMock wasNot called

  }
  verify(exactly = 1) {
   userServiceClientMock.getUserById(userId)
  }
  verify(exactly = 1) {
   activeReservationRepositoryMock.findByIdAndUserId(reservationId, userId)
  }

 }


 @Test
 fun patchCurrentSpecificReservation() {
 }

 @Test
 fun `getPastReservationsAdmin - should return past reservations of admin`() {


  val reservation = createTestPastReservationModel()

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every { pastReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit)) } answers {
   PageImpl(listOf(reservation))
  }


  val result: Page<GetPastReservationsDTO> = reservationService.getPastReservationsAdmin(
      limit, page,
      username = null,
      model = null,
      startDate = null,
      scheduledEndDate = null,
      pickupAddress = null,
      pickoffAddress = null,
      sort = null,
      order = null,
  )
  val content = result.content.first()

  assertEquals(1, result.totalElements)
  assertEquals(reservation.userId, content.userId)
  assertEquals(reservation.vehicle!!.licensePlate, content.licensePlate)
  assertEquals(reservation.scheduledEndDate, content.scheduledEndDate)
  assertEquals(reservation.startDate, content.startDate)
  assertEquals(reservation.pickupAddress, content.pickupAddress)
  assertEquals(reservation.pickoffAddress, content.pickoffAddress)
  assertEquals(reservation.vehicleEvaluation, content.vehicleEvaluation)
  assertEquals(reservation.evaluationDescription, content.evaluationDescription)


  verifySequence {
   pastReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit))
  }

  verify(exactly = 1) {
   pastReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit))
  }

 }

 @Test
 fun `getPastReservationsAdmin- should throw LimitPageNotValidException`() {


  assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getPastReservationsAdmin(
    0, 2,
    username = null,
    model = null,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = null,
    order = null
   )
  }

  verify {
   pastReservationRepositoryMock wasNot called
  }

 }


 @Test
 fun `getPastReservationsAdmin- should throw SortNotValidException`() {


  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  assertThrows(SortNotValidException::class.java) {
   reservationService.getPastReservations(
    userId, limit, page,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = ReservationSortField.STARTDATE,
    order = "Pippo"
   )
  }

  verify {
   pastReservationRepositoryMock wasNot called
  }

  verify(exactly = 1) {
   userServiceClientMock.getUserById(userId)
  }


 }

 @Test
 fun `getCurrentReservationsAdmin - it should return the Current reservation`() {

  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every { activeReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit)) } answers {
   PageImpl(listOf(reservation))
  }

  val result: Page<GetCurrentReservationsDTO> = reservationService.getCurrentReservationsAdmin(
   limit, page,
   username = null,
   model = null,
   startDate = null,
   scheduledEndDate = null,
   pickupAddress = null,
   pickoffAddress = null,
   sort = null,
   order = null
  )

  val content = result.content.first()
  assertEquals(1, result.totalElements)
  assertEquals(reservation.userId, content.userId)
  assertEquals(reservation.vehicle.licensePlate, content.licensePlate)
  assertEquals(reservation.scheduledEndDate, content.scheduledEndDate)
  assertEquals(reservation.startDate, content.startDate)
  assertEquals(reservation.pickupAddress, content.pickupAddress)
  assertEquals(reservation.pickoffAddress, content.pickoffAddress)


  verify {
   userServiceClientMock wasNot called
  }
  verify(exactly = 1) {
   activeReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit))
  }
 }

 @Test
 fun `getCurrentReservationsAdmin - it should throw UserNotFoundException`() {

  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserByUsername(any()) } returns null

  val ex = assertThrows(UserNotFoundException::class.java) {
   reservationService.getCurrentReservationsAdmin(
    limit, page,
    username = "user",
    model = null,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = null,
    order = null
   )
  }
  assertEquals("User not found", ex.message)
 }

 @Test
 fun `getCurrentReservationsAdmin - it should throw ReservationNotFoundException`() {

  val reservation = createTestActiveReservationModel()

  every { userServiceClientMock.getUserById(any()) } returns createTestUserResponse()

  every { activeReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit)) } answers {
   PageImpl(listOf(createTestActiveReservationModel()))
  }

  val ex = assertThrows(SortNotValidException::class.java) {
   reservationService.getCurrentReservationsAdmin(
    limit, page,
    username = null,
    model = null,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = ReservationSortField.STARTDATE,
    order = "h"
   )
  }
  assertEquals("order must be 'asc' or 'desc' when sort is provided", ex.message)
 }


 @Test
 fun `getPastReservations - should return current reservations`() {


  val reservation = createTestPastReservationModel()

  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  every { pastReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit)) } answers {
   PageImpl(listOf(reservation))
  }


  val result: Page<GetPastReservationsDTO> = reservationService.getPastReservations(
   userId, limit, page,
   startDate = null,
   scheduledEndDate = null,
   pickupAddress = null,
   pickoffAddress = null,
   sort = null,
   order = null
  )
  val content = result.content.first()

  assertEquals(1, result.totalElements)
  assertEquals(reservation.userId, content.userId)
  assertEquals(reservation.vehicle!!.licensePlate, content.licensePlate)
  assertEquals(reservation.scheduledEndDate, content.scheduledEndDate)
  assertEquals(reservation.startDate, content.startDate)
  assertEquals(reservation.pickupAddress, content.pickupAddress)
  assertEquals(reservation.pickoffAddress, content.pickoffAddress)
  assertEquals(reservation.vehicleEvaluation, content.vehicleEvaluation)
  assertEquals(reservation.evaluationDescription, content.evaluationDescription)


  verifySequence {
   userServiceClientMock.getUserById(userId)
   pastReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit))
  }

  verify(exactly = 1) {
   userServiceClientMock.getUserById(userId)
  }
  verify(exactly = 1) {
   pastReservationRepositoryMock.findAll(any(), PageRequest.of(page, limit))
  }

 }

 @Test
 fun `getPastReservations - should throw LimitPageNotValidException`() {


  assertThrows(LimitPageNotValidException::class.java) {
   reservationService.getPastReservations(
    userId, 0, 2,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = null,
    order = null
   )
  }

  verify {
   userServiceClientMock wasNot called
   pastReservationRepositoryMock wasNot called
  }

 }

 @Test
 fun `getPastReservations - should throw UserNotFoundException`() {


  every {userServiceClientMock.getUserById(userId) } returns null

  assertThrows(UserNotFoundException::class.java) {
   reservationService.getPastReservations(
    userId, limit, page,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = null,
    order = null
   )
  }

  verify {
   pastReservationRepositoryMock wasNot called
  }

  verify(exactly = 1) {
   userServiceClientMock.getUserById(userId)
  }


 }

 @Test
 fun `getPastReservations - should throw SortNotValidException`() {


  every { userServiceClientMock.getUserById(userId) } returns createTestUserResponse()

  assertThrows(SortNotValidException::class.java) {
   reservationService.getPastReservations(
    userId, limit, page,
    startDate = null,
    scheduledEndDate = null,
    pickupAddress = null,
    pickoffAddress = null,
    sort = ReservationSortField.STARTDATE,
    order = "Pippo"
   )
  }

  verify {
   pastReservationRepositoryMock wasNot called
  }

  verify(exactly = 1) {
   userServiceClientMock.getUserById(userId)
  }


 }


 @Test
 fun `putCurrentReservation - it should put the reservation`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every {
   activeReservationRepositoryMock.findOverlappingReservations(
    eq(reservationDTO.vehicleId),
    any(),
    any(),
    eq(reservationId)
   )
  } returns false

  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel().apply { pickupAddress = "newAdddres"; pickoffAddress = "newAdddres"; startDate = Date(2021,2,20); scheduledEndDate = Date(2021,2,21)   } }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }



 }

 @Test
 fun `putCurrentReservation - it should throw ReservationNotFoundException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {  userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every {
   activeReservationRepositoryMock.findOverlappingReservations(
    eq(reservationDTO.vehicleId),
    any(),
    any(),
    eq(reservationId)
   )
  } returns false

  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }

 @Test
 fun `putCurrentReservation - it should throw UserNotFoundException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every {
   activeReservationRepositoryMock.findOverlappingReservations(
    eq(reservationDTO.vehicleId),
    any(),
    any(),
    eq(reservationId)
   )
  } returns false

  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }

 @Test
 fun `putCurrentReservation - it should throw UserMismatchException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every {
   activeReservationRepositoryMock.findOverlappingReservations(
    eq(reservationDTO.vehicleId),
    any(),
    any(),
    eq(reservationId)
   )
  } returns false

  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }

 @Test
 fun `putCurrentReservation - it should throw NotAllowedException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every { activeReservationRepositoryMock.findOverlappingReservations(reservationDTO.vehicleId,createReservationModel.startDate,createReservationModel.scheduledEndDate,reservationId) } returns  false
  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }

 @Test
 fun `putCurrentReservation - it should throw ErrorDateReservationException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every { activeReservationRepositoryMock.findOverlappingReservations(reservationDTO.vehicleId,createReservationModel.startDate,createReservationModel.scheduledEndDate,reservationId) } returns  false
  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }

 @Test
 fun `putCurrentReservation - it should throw VehicleNotFoundException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every { activeReservationRepositoryMock.findOverlappingReservations(reservationDTO.vehicleId,createReservationModel.startDate,createReservationModel.scheduledEndDate,reservationId) } returns  false
  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }

 @Test
 fun `putCurrentReservation - it should throw OverlapDateReservationException`() {

  val createReservationModel = createTestActiveReservationModel()
  val reservationDTO = CreateReservationDTO(
      userId = createReservationModel.userId,
      pickupAddress = "newAdddres",
      pickoffAddress = "newAdddres",
      vehicleId = createReservationModel.vehicle.id,
      startDate = Date(2021, 2, 20),
      scheduledEndDate = Date(2021, 2, 21),
      totalAmount = 10.0,
      billingAddress = "via roma 2",
      country = "IT",
      zipCode = "5456",
  )

  every { activeReservationRepositoryMock.findById(reservationId) } returns Optional.of(createReservationModel)
  every {   userServiceClientMock.getUserById(userId)  } returns createTestUserResponse()
  every { vehicleRepositoryMock.findById(vehicleId) } returns Optional.of(createTestVehicle())
  every { activeReservationRepositoryMock.findOverlappingReservations(reservationDTO.vehicleId,createReservationModel.startDate,createReservationModel.scheduledEndDate,reservationId) } returns  false
  every { activeReservationRepositoryMock.save(any()) } answers { createTestActiveReservationModel() }

  reservationService.putCurrentReservation(userId, reservationId, reservationDTO)

  verify(exactly = 1) { activeReservationRepositoryMock.save(any()) }


 }
}
