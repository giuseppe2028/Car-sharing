package org.wa2.reservationservice.unit

import io.mockk.*
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.dtos.toDTO
import org.wa2.reservationservice.dtos.toEntity
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.enums.CarModelSortField
import org.wa2.reservationservice.exceptions.CarModelNotFoundException
import org.wa2.reservationservice.exceptions.DuplicateCarModelException
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.SortNotValidException
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.services.CarModelServiceImpl
import org.wa2.reservationservice.unit.util.createTestCarModel
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class CarModelServiceImplTest {

    /**
     * getAllCarModels
     */
    @Test
    fun `getAllCarModels - provide valid limit and page values, should retrieve all car models`() {
        // ARRANGE
        val car = createTestCarModel()
        val page = 0
        val limit = 10
        val pageResult = PageImpl(listOf(car))

        val repo = mockk<CarModelRepository>()
        every { repo.findAll(any(), PageRequest.of(page, limit))} returns pageResult

        val service = CarModelServiceImpl(repo)

        // ACT
        val result = service.getAllCarModels(limit, page, null, null, null, null, null, null, null, null, null, null, null)

        // ASSERT
        assertEquals(1, result.totalElements)
        assertEquals(car.id, result.content.first().id)
        verify(exactly = 1){
            repo.findAll(any(), PageRequest.of(page, limit))
        }
    }

    @Test
    fun `getAllCarModels - provide valid limit and page values, should retrieve empty paginated car models`() {
        // ARRANGE
        val emptyPageResult = PageImpl<CarModel>(emptyList())
        val page = 0
        val limit = 10

        val repo = mockk<CarModelRepository>()
        every { repo.findAll(any(), PageRequest.of(page, limit))} returns emptyPageResult

        val service = CarModelServiceImpl(repo)
        // ACT
        val result = service.getAllCarModels(limit, page, null, null, null, null, null, null, null, null, null, null, null)

        // ASSERT
        assertEquals(0, result.totalElements)
        assertTrue(result.content.isEmpty())
        verify (exactly = 1) {
            repo.findAll(any(), PageRequest.of(page, limit))
        }
    }

    @Test
    fun `getAllCarModels - provide negative limit, should throw LimitPageNotValidException`() {
        // ARRANGE
        val car = createTestCarModel()
        val page = 0
        val limit = -1

        val repo = mockk<CarModelRepository>()
        val service = CarModelServiceImpl(repo)

        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> {
            service.getAllCarModels(limit, page, null, null, null, null, null, null, null, null, null, null, null)
        }

        assertEquals("Limit or page must be greater than zero", exception.message)
        verify{
            repo wasNot Called
        }
    }

    @Test
    fun `getAllCarModels - provide negative page, should throw LimitPageNotValidException`() {
        // ARRANGE
        val car = createTestCarModel()
        val page = -1
        val limit = 10

        val repo = mockk<CarModelRepository>()
        val service = CarModelServiceImpl(repo)

        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> {
            service.getAllCarModels(limit, page, null, null, null, null, null, null, null, null, null, null, null)
        }

        assertEquals("Limit or page must be greater than zero", exception.message)
        verify{
            repo wasNot Called
        }
    }

    @Test
    fun `getAllCarModels - provide negative page and negative limit, should throw LimitPageNotValidException`() {
        // ARRANGE
        val car = createTestCarModel()
        val page = -10
        val limit = -1

        val repo = mockk<CarModelRepository>()
        val service = CarModelServiceImpl(repo)

        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> {
            service.getAllCarModels(limit, page, null, null, null, null, null, null, null, null, null, null, null)
        }

        assertEquals("Limit or page must be greater than zero", exception.message)
        verify{
            repo wasNot Called
        }
    }

    @Test
    fun `getAllCarModels - provide valid sort and invalid order, should throw SortNotValidException`() {
        // ARRANGE
        val car = createTestCarModel()
        val page = 0
        val limit = 10

        val repo = mockk<CarModelRepository>()
        val service = CarModelServiceImpl(repo)

        // ACT & ASSERT
        val exception = assertFailsWith<SortNotValidException> {
            service.getAllCarModels(limit, page, null, null, null, null, null, null, null, null, null, CarModelSortField.MODEL, "some value")
        }

        assertEquals("order must be 'asc' or 'desc' when sort is provided", exception.message)
        verify{
            repo wasNot Called
        }
    }

    /**
     * getCarModel
     */
    @Test
    fun `getCarModel - provide existing car model id, should return valid CarModelDTO`() {
        // ARRANGE
        val id :Long = 1L
        val car :CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)

        val repo = mockk<CarModelRepository>()
        every { repo.findCarModelById(id) } returns car

        val service = CarModelServiceImpl(repo)

        // ACT
        val dto :CarModelDTO = service.getCarModel(id)

        // ASSERT
        assertEquals(dto, car.toDTO())
        assertEquals(dto.id, id)
        assertEquals(dto.brand, "Fiat")
        assertEquals(dto.model, "Panda")
        assertEquals(dto.modelYear, 1980)
        assertEquals(dto.segment, null)
        assertEquals(dto.infotainmentOptions, listOf("radio", "handsfree"))
        assertEquals(dto.safetyFeatures, listOf("seatbelt", "ABS"))
        assertEquals(dto.doors, 4)
        assertEquals(dto.seats, 5)
        assertEquals(dto.luggageCapacity, 300)
        assertEquals(dto.category, "everyday")
        assertEquals(dto.engineType, "petrol")
        assertEquals(dto.transmission, "manual")
        assertEquals(dto.drivetrain, "FWD")
        assertEquals(dto.displacement, 1200.00)
        assertEquals(dto.airConditioning, true)
        assertEquals(dto.dailyPrice, 99.90)

        verify (exactly = 1){
            repo.findCarModelById(1)
        }
    }

    @Test
    fun `getCarModel - provide non-existing car model id, should throw CarModelNotFoundException`() {
        // ARRANGE
        val id : Long = 2L
        val repo = spyk<CarModelRepository>()
        every { repo.findCarModelById(id) } returns null

        val service = CarModelServiceImpl(repo)

        // ACT && ASSERT
        val exception = assertFailsWith<CarModelNotFoundException> {
            service.getCarModel(id)
        }
        Assertions.assertThat(exception.message).contains("Error: car Model with id $id Not Found")
        verify (exactly = 1) {
            repo.findCarModelById(id)
        }
    }

    /**
     * insertCarModel
     */
    @Test
    fun `insertCarModel - provide non-existing car model, should insert it`() {
        // ARRANGE
        val dto :CarModelDTO = CarModelDTO(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val entity : CarModel = dto.toEntity()

        val repo = mockk<CarModelRepository>()
        every { repo.existsCarModelByModelAndBrand("Panda","Fiat") } returns false
        every { repo.save(any()) } returns entity

        val service = CarModelServiceImpl(repo)

        // ACT
        val dtoInserted = service.insertCarModel(dto)

        println("Expected: ${entity.toDTO()}")
        println("Actual: $dtoInserted")

        // ASSERT
        assertEquals(entity.toDTO(), dtoInserted)
        assertEquals(dtoInserted.id, 1L)
        assertEquals(dtoInserted.brand, "Fiat")
        assertEquals(dtoInserted.model, "Panda")
        assertEquals(dtoInserted.modelYear, 1980)
        assertEquals(dtoInserted.segment, null)
        assertEquals(dtoInserted.infotainmentOptions, listOf("radio", "handsfree"))
        assertEquals(dtoInserted.safetyFeatures, listOf("seatbelt", "ABS"))
        assertEquals(dtoInserted.doors, 4)
        assertEquals(dtoInserted.seats, 5)
        assertEquals(dtoInserted.luggageCapacity, 300)
        assertEquals(dtoInserted.category, "everyday")
        assertEquals(dtoInserted.engineType, "petrol")
        assertEquals(dtoInserted.transmission, "manual")
        assertEquals(dtoInserted.drivetrain, "FWD")
        assertEquals(dtoInserted.displacement, 1200.00)
        assertEquals(dtoInserted.airConditioning, true)
        assertEquals(dtoInserted.dailyPrice, 99.90)

        verifySequence {
            repo.existsCarModelByModelAndBrand(dto.model,dto.brand)
            repo.save(any())
        }
    }

    @Test
    fun `insertCarModel - provide existing duplicate car model (same brand + model), should throw DuplicateCarModelException`() {
        // ARRANGE
        val dto :CarModelDTO = CarModelDTO(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)

        val repo = spyk<CarModelRepository>()
        every { repo.existsCarModelByModelAndBrand(dto.model, dto.brand) } returns true

        val service = CarModelServiceImpl(repo)

        // ACT && ASSERT
        val exception = assertFailsWith<DuplicateCarModelException> {
            service.insertCarModel(dto)
        }
        Assertions.assertThat(exception.message).contains("Error: car with brand ${dto.brand} and model ${dto.model} already exists")
        verify (exactly = 1) {
            repo.existsCarModelByModelAndBrand(dto.model, dto.brand)
        }
        verify (exactly = 0) {
            repo.save(any())
        }
    }


    /**
     * modifyCarModel
     */
    @Test
    fun `modifyCarModel - provide existing car model id and some new car model data, should modify car model data`() {
        // ARRANGE
        val id :Long = 1L
        val dto : CarModelDTO = CarModelDTO(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val entity : CarModel = dto.toEntity()

        val repo = mockk<CarModelRepository>()
        every { repo.existsById(id) } returns true
        every { repo.save(any()) } returns entity

        val service = CarModelServiceImpl(repo)

        // ACT
        val dtoModified = service.modifyCarModel(id, dto)

        // ASSERT
        assertEquals(entity.toDTO(), dtoModified)
        verifySequence {
            repo.existsById(id)
            repo.save(any())
        }
    }

    @Test
    fun `modifyCarModel - provide mismatching ids for car model in path and body, should throw ResponseStatusException`() {
        // ARRANGE
        val id :Long = 2L
        val dto :CarModelDTO = CarModelDTO(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)

        val repo = spyk<CarModelRepository>()
        val service = CarModelServiceImpl(repo)

        // ACT && ASSERT
        val exception = assertFailsWith<ResponseStatusException> {
            service.modifyCarModel(id, dto)
        }
        Assertions.assertThat(exception.message).contains("ID mismatch between path and body")
        verify{
            repo wasNot Called
        }

    }

    @Test
    fun `modifyCarModel - provide non-existing car model id, should throw CarModelNotFoundException`() {
        // ARRANGE
        val id :Long = 3L
        val dto :CarModelDTO = CarModelDTO(id = 3L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)

        val repo = spyk<CarModelRepository>()
        every { repo.existsById(id) } returns false

        val service = CarModelServiceImpl(repo)

        // ACT && ASSERT
        val exception = assertFailsWith<CarModelNotFoundException> {
            service.modifyCarModel(id, dto)
        }
        Assertions.assertThat(exception.message).contains("Error: car model with id ${dto.id} not found")
        verify (exactly = 1){
            repo.existsById(id)
        }
        verify (exactly = 0) {
            repo.save(any())
        }
    }

    /**
     * deleteCarModel
     */
    @Test
    fun `deleteCarModel - provide existing car model id, should delete corresponding car model`() {
        // ARRANGE
        val id :Long = 1L

        val repo = spyk<CarModelRepository>()
        every { repo.existsById(id) } returns true
        every { repo.deleteCarModelById(id) } returns Unit

        val service = CarModelServiceImpl(repo)

        // ACT
        service.deleteCarModel(id)

        // ASSERT
        verifySequence {
            repo.existsById(id)
            repo.deleteCarModelById(id)
        }
    }

    @Test
    fun `deleteCarModel - provide non-existing car model id, should throw CarModelNotFoundException`() {
        // ARRANGE
        val id :Long = 3L

        val repo = spyk<CarModelRepository>()
        every { repo.existsById(id) } returns false

        val service = CarModelServiceImpl(repo)

        // ACT && ASSERT
        val exception = assertFailsWith<CarModelNotFoundException> {
            service.deleteCarModel(id)
        }
        Assertions.assertThat(exception.message).contains("Error: car model with id $id not found")
        verify (exactly = 1){
            repo.existsById(id)
        }
        verify (exactly = 0){
            repo.deleteCarModelById(id)
        }
    }

}