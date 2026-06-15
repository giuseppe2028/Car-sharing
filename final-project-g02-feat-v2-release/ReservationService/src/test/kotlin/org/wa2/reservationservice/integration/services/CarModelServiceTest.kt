package org.wa2.reservationservice.integration.services

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.enums.CarModelSortField
import org.wa2.reservationservice.exceptions.CarModelNotFoundException
import org.wa2.reservationservice.exceptions.DuplicateCarModelException
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.SortNotValidException
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.services.CarModelService
import kotlin.test.assertEquals

@Transactional
class CarModelServiceTest : IntegrationTest() {
    @Autowired
    private lateinit var carModelService : CarModelService

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @BeforeEach
    fun cleanBefore(){
        carModelRepository.deleteAll()
    }

    @AfterEach
    fun cleanAfter(){
        carModelRepository.deleteAll()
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

    val modifyCarModelDTO = CarModelDTO(
        model = "Panda",
        brand = "Fiat",
        modelYear = 2000,
        infotainmentOptions = listOf(),
        safetyFeatures = listOf(),
        id = 1,
        displacement = 150.0,
        transmission = "MANUAL",
        dailyPrice = 99.90,
        drivetrain = "FWD",
        engineType = "DIESEL",
        seats = 5,
        doors = 4,
        segment = "Segment",
        category = "SUV",
        airConditioning = true,
        luggageCapacity = 400
    )

    @BeforeEach
    fun setupBefore() {
        carModelRepository.deleteAll()
    }

    @AfterEach
    fun setupAfter() {
        carModelRepository.deleteAll()
    }

    @Test
    fun `getAllCarModels returns list of car models`(){
        // ARRANGE
        val insertCarModel1 = carModelService.insertCarModel(createCarModelDTO)
        // ACT
        val result = carModelService.getAllCarModels(
            limit = 2,
            page = 0,
            model = null,
            year = null,
            brand = null,
            engineType = null,
            segment = null,
            seatingCapacity = null,
            startingPrice = null,
            endPrice = null,
            trasmission = null,
            sort = null,
            order = null
        )
        val content = result.content.first()
        // ASSERT
        assertEquals(1, result.totalElements)
        assertEquals(insertCarModel1.model,content.model)
        assertEquals(insertCarModel1.brand,content.brand)
        assertEquals(insertCarModel1.modelYear,content.modelYear)
    }

    @Test
    fun `getAllCarModels - LimitPageNotValidException`(){
        val insertCarModel1 = carModelService.insertCarModel(createCarModelDTO)
        assertThrows<LimitPageNotValidException> {
            carModelService.getAllCarModels(
                limit = -1,
                page = 0,
                model = null,
                year = null,
                brand = null,
                engineType = null,
                segment = null,
                seatingCapacity = null,
                startingPrice = null,
                endPrice = null,
                trasmission = null,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `getAllCarModels - SortNotValidException`(){
        val insertCarModel1 = carModelService.insertCarModel(createCarModelDTO)
        assertThrows<SortNotValidException> {
            carModelService.getAllCarModels(
                limit = 10,
                page = 0,
                model = null,
                year = null,
                brand = null,
                engineType = null,
                segment = null,
                seatingCapacity = null,
                startingPrice = null,
                endPrice = null,
                trasmission = null,
                sort = CarModelSortField.MODEL,
                order = "value"
            )
        }
    }

    @Test
    fun `getCarModel returns car model`(){
        val insertCarModel1 = carModelService.insertCarModel(createCarModelDTO)
        val result = carModelService.getCarModel(insertCarModel1.id)
        assertEquals(insertCarModel1.model,result.model)
        assertEquals(insertCarModel1.brand,result.brand)
        assertEquals(insertCarModel1.modelYear,result.modelYear)
    }

    @Test
    fun `getCarModel - CarModelNotFoundException`() {
        val insertCarModel1 = carModelService.insertCarModel(createCarModelDTO)
        assertThrows<CarModelNotFoundException> {
            carModelService.getCarModel(2)
        }

    }

    @Test
    fun `insertCarModel - success`(){
        val carModelDTO = carModelService.insertCarModel(createCarModelDTO)
        assertEquals(createCarModelDTO.model, carModelDTO.model)
        assertEquals(createCarModelDTO.brand, carModelDTO.brand)
        assertEquals(createCarModelDTO.modelYear, carModelDTO.modelYear)
    }

    @Test
    fun `insertCarModel - DuplicateCarModelException`(){
        val carModelDTO = carModelService.insertCarModel(createCarModelDTO)
        assertThrows<DuplicateCarModelException> {
            carModelService.insertCarModel(createCarModelDTO)
        }
    }

    @Test
    fun `modifyCarModel - success`(){
        val carModelDTO = carModelService.insertCarModel(createCarModelDTO)
        val carModelDTOtoModify = carModelDTO.copy(id = carModelDTO.id, dailyPrice = modifyCarModelDTO.dailyPrice, displacement = modifyCarModelDTO.displacement)

        val modifiedCarModelDTO = carModelService.modifyCarModel(carModelDTO.id, carModelDTOtoModify)

        assertEquals(carModelDTOtoModify.dailyPrice, modifiedCarModelDTO.dailyPrice)
        assertEquals(carModelDTOtoModify.displacement, modifiedCarModelDTO.displacement)
    }

    @Test
    fun `modifyCarModel - ResponseStatusException`(){
        val carModelDTO = carModelService.insertCarModel(createCarModelDTO)
        val dummyCarModelId = 2L
        assertThrows<ResponseStatusException> {
            carModelService.modifyCarModel(dummyCarModelId, modifyCarModelDTO)
        }
    }

    @Test
    fun `modifyCarModel - CarModelNotFoundException`(){
        // empty db
        assertThrows<CarModelNotFoundException> {
            carModelService.modifyCarModel(modifyCarModelDTO.id, modifyCarModelDTO)
        }
    }

    @Test
    fun `deleteCarModel - success`(){
        val carModelDTO = carModelService.insertCarModel(createCarModelDTO)

        carModelService.deleteCarModel(carModelDTO.id)
        assertThrows<CarModelNotFoundException> {
            carModelService.deleteCarModel(carModelDTO.id)
        }
    }

    @Test
    fun `deleteCarModel - CarModelNotFoundException`(){
        val dummyCarModelId = 2L
        assertThrows<CarModelNotFoundException> {
            carModelService.deleteCarModel(dummyCarModelId)
        }
    }
}