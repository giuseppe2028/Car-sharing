package org.wa2.reservationservice.integration.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.CarModelRepository

@AutoConfigureMockMvc
class CarModelControllerTest : IntegrationTest(){

    private lateinit var model: CarModelDTO

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private val baseUrl = "/api/v1"

    @Autowired
    private lateinit var carModelRepository: CarModelRepository


    @BeforeEach
    fun cleanBefore() {
        carModelRepository.deleteAll()
    }

    @AfterEach
    fun cleanAfter() {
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

    fun createCarModel(carModelDTO: CarModelDTO): CarModelDTO {

        val result = mockMvc.post("$baseUrl/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(carModelDTO)
        }.andExpect {
            status { isCreated() }
        }

        return objectMapper.readValue(result.andReturn().response.contentAsString, CarModelDTO::class.java)
    }

    @Test
    fun `get all car models`(){
        model = createCarModel(createCarModelDTO)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Panda") }
            jsonPath("$.content[0].brand") { value("Fiat") }
        }
    }

    @Test
    fun `get all car models - filter by modelYear`(){
        val filterModelYear = 2021
        val carModel1 = createCarModelDTO
        val carModel2 = createCarModelDTO.copy(model = "Punto", modelYear = 2021)
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("year", "$filterModelYear")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Punto") }
            jsonPath("$.content[0].brand") { value("Fiat") }
            jsonPath("$.content[0].modelYear") { value(filterModelYear) }
        }
    }

    @Test
    fun `get all car models - filter by model`(){
        val filterModel = "Punto"
        val carModel1 = createCarModelDTO
        val carModel2 = createCarModelDTO.copy(model = "Punto")
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("model", "$filterModel")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value(filterModel) }
            jsonPath("$.content[0].brand") { value("Fiat") }
        }
    }

    @Test
    fun `get all car models - filter by brand`(){
        val filterBrand = "Toyota"
        val carModel1 = createCarModelDTO
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota")
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("brand", "$filterBrand")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Corolla") }
            jsonPath("$.content[0].brand") { value(filterBrand) }
        }
    }

    @Test
    fun `get all car models - filter by engineType`(){
        val filterEngineType = "ELECTRIC"
        val carModel1 = createCarModelDTO
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota")
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("engineType", "$filterEngineType")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Panda") }
            jsonPath("$.content[0].engineType") { value(filterEngineType) }
        }
    }

    @Test
    fun `get all car models - filter by segment`(){
        val filterSegment = "everyday"
        val carModel1 = createCarModelDTO
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota", segment = "everyday")
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("segment", "$filterSegment")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Corolla") }
            jsonPath("$.content[0].brand") { value("Toyota") }
        }
    }

    @Test
    fun `get all car models - filter by seatingCapacity`(){
        val filterSeatingCapacity = 4
        val carModel1 = createCarModelDTO
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota", seats = 4)
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("seating_capacity", "$filterSeatingCapacity")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Corolla") }
            jsonPath("$.content[0].seats") { value(filterSeatingCapacity) }
        }
    }

    @Test
    fun `get all car models - filter by startingPrice`(){

        val filterStartingPrice = 90.0
        val carModel0 = createCarModelDTO
        val carModel1 = createCarModelDTO.copy(model="California", brand="Ferrari", dailyPrice=300.99)
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota", dailyPrice = 80.59)
        createCarModel(carModel0)
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("starting_price", "$filterStartingPrice")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Panda") }
            jsonPath("$.content[1].model") { value("California") }
        }
    }

    @Test
    fun `get all car models - filter by endPrice`(){
        val filterEndingPrice = 120.0
        val carModel0 = createCarModelDTO
        val carModel1 = createCarModelDTO.copy(model="California", brand="Ferrari", dailyPrice=300.99)
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota", dailyPrice = 90.59)
        createCarModel(carModel0)
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("end_price", "$filterEndingPrice")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Panda") }
            jsonPath("$.content[1].model") { value("Corolla") }
        }
    }

    @Test
    fun `get all car models - filter by trasmission`(){
        val filterTrasmission = "MANUAL"
        val carModel0 = createCarModelDTO
        val carModel1 = createCarModelDTO.copy(model="California", brand="Ferrari", transmission = "AUTOMATIC")
        createCarModel(carModel0)
        createCarModel(carModel1)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("trasmission", "$filterTrasmission")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Panda") }

        }
    }

    @Test
    fun `get all car models - sorted in ASC order`(){
        val carModel0 = createCarModelDTO
        val carModel1 = createCarModelDTO.copy(model="California", brand="Ferrari", dailyPrice=300.99)
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota", dailyPrice = 80.59)
        createCarModel(carModel0)
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("sort", "STARTING_PRICE")
            param("order", "asc")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("Corolla") }
            jsonPath("$.content[1].model") { value("Panda") }
            jsonPath("$.content[2].model") { value("California") }
        }
    }

    @Test
    fun `get all car models - sorted in DESC order`(){
        val carModel0 = createCarModelDTO
        val carModel1 = createCarModelDTO.copy(model="California", brand="Ferrari", dailyPrice=300.99)
        val carModel2 = createCarModelDTO.copy(model = "Corolla", brand="Toyota", dailyPrice = 80.59)
        createCarModel(carModel0)
        createCarModel(carModel1)
        createCarModel(carModel2)

        mockMvc.get("$baseUrl/models") {
            param("limit", "10")
            param("page", "0")
            param("sort", "STARTING_PRICE")
            param("order", "desc")
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content[0].model") { value("California") }
            jsonPath("$.content[1].model") { value("Panda") }
            jsonPath("$.content[2].model") { value("Corolla") }
        }
    }

    @Test
    fun `getSpecificCarModel - success`(){
        model = createCarModel(createCarModelDTO)
        mockMvc.get("$baseUrl/models/${model.id}") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.model") { value("Panda") }
            jsonPath("$.brand") { value("Fiat") }
        }
    }

    @Test
    fun `postSpecificCarModel - success`() {
        mockMvc.post("$baseUrl/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createCarModelDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.model") { value("Panda") }
            jsonPath("$.brand") { value("Fiat") }
        }
    }

    @Test
    fun `putSpecificCarModel - success`() {
        model = createCarModel(createCarModelDTO)
        val modifiedCarModelDTO = model.copy(id = model.id, displacement = 200.0, dailyPrice = 100.99)

        mockMvc.put("$baseUrl/models/${model.id}") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(modifiedCarModelDTO)
        }.andExpect {
            status { isOk() }
            jsonPath("$.displacement") { value(200.0) }
            jsonPath("$.dailyPrice") { value(100.99) }
        }
    }

    @Test
    fun `deleteSpecificCarModel - success`() {
        model = createCarModel(createCarModelDTO)

        mockMvc.delete("$baseUrl/models/${model.id}")
            .andExpect {
                status { isOk() }
            }
        mockMvc.get("$baseUrl/models/${model.id}")
            .andExpect {
                status { isNotFound() }
            }
    }

}