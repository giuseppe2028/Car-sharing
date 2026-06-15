package org.wa2.reservationservice.integration

import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.annotation.Rollback
import org.wa2.reservationservice.dtos.AllCarModelDTO
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.PastReservationRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CarModelE2ETest : IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var reservationRepository: ActiveReservationRepository

    @Autowired
    private lateinit var pastReservationRepository : PastReservationRepository

    private fun getBaseUrl() = "http://localhost:$port/api/v1"

//    @BeforeEach
//    @Transactional
//    fun setup() {
//        pastReservationRepository.deleteAll()
//        reservationRepository.deleteAll()
//        vehicleRepository.deleteAll()
//        carModelRepository.deleteAll()
//    }


    @Test
    @Transactional
    @Rollback
    fun `get all car models - success`() {

        val carModelDTO = createSampleCarModelDTO(index = 0)

        val carModelCreated = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        ).body!!

        var url = "${getBaseUrl()}/models"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<AllCarModelDTO>>() {}
        )

        println("CONTENT ${response.body!!.content}")

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(1, response.body!!.content.size)
        assertEquals(carModelDTO.model, response.body!!.content[0].model)
        assertEquals(carModelDTO.brand, response.body!!.content[0].brand)

        url = "${getBaseUrl()}/models/${carModelCreated.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `get all car models with filtering - success`() {

        // Create two car models with different brands
        val teslaModel = createSampleCarModelDTO(brand = "Tesla", index = 1)
        val bmwModel = createSampleCarModelDTO(brand = "BMW", index = 2)
        val teslaCreated = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            teslaModel,
            CarModelDTO::class.java
        ).body!!
        val bmwCreated = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            bmwModel,
            CarModelDTO::class.java
        ).body!!

        // Filter by brand
        var url = "${getBaseUrl()}/models?brand=Tesla1"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<AllCarModelDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(1, response.body!!.content.size)
        assertEquals("Tesla1", response.body!!.content[0].brand)

        url = "${getBaseUrl()}/models/${teslaCreated.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        url = "${getBaseUrl()}/models/${bmwCreated.id}"


        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `get all car models with sorting - success`() {
        // Create two car models with different years
        val model2020 = createSampleCarModelDTO(model = "Model A", modelYear = 2020, index = 3)
        val model2022 = createSampleCarModelDTO(model = "Model B", modelYear = 2022, index = 4)
        val model2020Created = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            model2020,
            CarModelDTO::class.java
        ).body!!

        val model2022Created = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            model2022,
            CarModelDTO::class.java
        ).body!!

        // Sort by year in descending order
        var url = "${getBaseUrl()}/models?sort=YEAR&order=desc"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<AllCarModelDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(2, response.body!!.content.size)
        assertEquals(2022-4, response.body!!.content[0].modelYear)
        assertEquals(2020-3, response.body!!.content[1].modelYear)

        url = "${getBaseUrl()}/models/${model2020Created.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        url = "${getBaseUrl()}/models/${model2022Created.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `get all car models with pagination - success`() {
        // Create multiple car models
        val modelsList = mutableListOf<CarModelDTO>()
        for (i in 1..5) {
            val model = createSampleCarModelDTO(model = "Model $i", index = 5)
            modelsList.add(
                restTemplate.postForEntity(
                    "${getBaseUrl()}/models/",
                    model,
                    CarModelDTO::class.java
                ).body!!
            )
        }

        // Get first page with 2 results
        var url = "${getBaseUrl()}/models?limit=2&page=0"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            object : ParameterizedTypeReference<RestResponsePage<AllCarModelDTO>>() {}
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(2, response.body!!.content.size)
        assertEquals(5, response.body!!.totalElements)

        for (model in modelsList) {
            url = "${getBaseUrl()}/models/${model.id}"

            // Delete the model
            restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                String::class.java
            )
        }
    }
    @Test
    @Transactional
    @Rollback
    fun `get all car models with invalid pagination - bad request`() {
        val url = "${getBaseUrl()}/models?limit=-1&page=-1"

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `get specific car model - success`() {
        val carModelDTO = createSampleCarModelDTO(index = 6)
        val createdModel = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        ).body!!
        assertNotNull(createdModel)

        val modelId = createdModel.id

        var url = "${getBaseUrl()}/models/$modelId"

        val response = restTemplate.getForEntity(
            url,
            CarModelDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(carModelDTO.model, response.body!!.model)
        assertEquals(carModelDTO.brand, response.body!!.brand)

        url = "${getBaseUrl()}/models/${createdModel.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `get specific car model - model not found`() {
        val nonExistentId = 999L

        val url = "${getBaseUrl()}/models/$nonExistentId"

        val response = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `create car model - success`() {
        val carModelDTO = createSampleCarModelDTO(index = 7)

        var url = "${getBaseUrl()}/models/"

        val response = restTemplate.postForEntity(
            url,
            carModelDTO,
            CarModelDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body)
        assertEquals(carModelDTO.model, response.body!!.model)
        assertEquals(carModelDTO.brand, response.body!!.brand)
        assertTrue(response.body!!.id > 0)

        url = "${getBaseUrl()}/models/${response.body!!.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `create car model - bad request`() {
        // Create a model with invalid data (missing required fields)
        val invalidModel = CarModelDTO(
            model = "",  // Empty model name
            brand = "Tesla",
            modelYear = 2022,
            infotainmentOptions = emptyList(),
            safetyFeatures = emptyList(),
            id = 0,
            displacement = -100.0,  // Negative displacement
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

        val url = "${getBaseUrl()}/models/"

        val response = restTemplate.postForEntity(
            url,
            invalidModel,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `create car model - conflict`() {
        // Create a car model
        val carModelDTO = createSampleCarModelDTO(index = 8)
        val createdCarModel = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        ).body!!

        // Try to create the same model again
        var url = "${getBaseUrl()}/models/"

        val response = restTemplate.postForEntity(
            url,
            carModelDTO,
            String::class.java
        )

        assertEquals(HttpStatus.CONFLICT, response.statusCode)
        assertTrue { response.body!!.contains("already exists") }

        url = "${getBaseUrl()}/models/${createdCarModel.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `update car model - success`() {

        // Create a car model first
        val carModelDTO = createSampleCarModelDTO(index = 9)
        val createdModel = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        ).body!!
        assertNotNull(createdModel)
        val modelId = createdModel.id

        // Update model with new values
        val updatedModel = carModelDTO.copy(
            id = modelId,
            brand = "Updated Brand",
            modelYear = 2023,
            dailyPrice = 150.0
        )

        var url = "${getBaseUrl()}/models/$modelId"
        val requestEntity = HttpEntity(updatedModel)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            CarModelDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)
        assertEquals(updatedModel.brand, response.body!!.brand)
        assertEquals(updatedModel.modelYear, response.body!!.modelYear)
        assertEquals(updatedModel.dailyPrice, response.body!!.dailyPrice)

        url = "${getBaseUrl()}/models/${createdModel.id}"

        // Delete the model
        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `update car model - not found`() {
        val nonExistentId = 999L
        val carModelDTO = createSampleCarModelDTO(index = 10).copy(id = nonExistentId)

        val url = "${getBaseUrl()}/models/$nonExistentId"
        val requestEntity = HttpEntity(carModelDTO)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `update car model - bad request`() {
        // Create a car model first
        val carModelDTO = createSampleCarModelDTO(index = 11)
        val createdModel = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        ).body!!
        assertNotNull(createdModel)

        val modelId = createdModel.id

        // Try to update with invalid data
        val invalidUpdate = carModelDTO.copy(
            id = modelId,
            model = "",  // Empty model name
            dailyPrice = -10.0  // Negative price
        )

        var url = "${getBaseUrl()}/models/$modelId"
        val requestEntity = HttpEntity(invalidUpdate)

        val response = restTemplate.exchange(
            url,
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)

        url = "${getBaseUrl()}/models/$modelId"

        // Delete the model
        val deleteResponse = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `delete car model - success`() {
        // Create a car model first
        val carModelDTO = createSampleCarModelDTO(index = 12)
        val createdModel = restTemplate.postForEntity(
            "${getBaseUrl()}/models/",
            carModelDTO,
            CarModelDTO::class.java
        ).body

        assertNotNull(createdModel)

        val modelId = createdModel.id

        val url = "${getBaseUrl()}/models/$modelId"

        // Delete the model
        val deleteResponse = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.OK, deleteResponse.statusCode)

        // Try to get the deleted model
        val getResponse = restTemplate.getForEntity(
            url,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, getResponse.statusCode)
    }

    @Test
    @Transactional
    @Rollback
    fun `delete car model - not found`() {
        val nonExistentId = 999L
        val url = "${getBaseUrl()}/models/$nonExistentId"

        val response = restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    private fun createSampleCarModelDTO(
        model: String = "Model X",
        brand: String = "Tesla",
        modelYear: Int = 2022,
        index: Int
    ): CarModelDTO {
        return CarModelDTO(
            model = model + index,
            brand = brand + index,
            modelYear = modelYear - index,
            infotainmentOptions = listOf("Navigation", "Bluetooth"),
            safetyFeatures = listOf("ABS", "Airbags"),
            id = 0,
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
    }
}