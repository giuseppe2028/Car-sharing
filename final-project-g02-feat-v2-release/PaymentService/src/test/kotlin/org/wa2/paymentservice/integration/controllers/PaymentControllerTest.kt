package org.wa2.paymentservice.integration.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.wa2.paymentservice.dtos.PaymentOrderCreateDTO
import org.wa2.paymentservice.dtos.toDTO
import org.wa2.paymentservice.integration.IntegrationTest
import org.wa2.paymentservice.repositories.PaymentRepository
import kotlin.test.assertTrue


@AutoConfigureMockMvc
class PaymentControllerTest: IntegrationTest(){
    private val baseUrl = "/api/v1/orders"

    @Autowired
    private lateinit var mockMvc: MockMvc
    @Autowired
    private lateinit var objectMapper: ObjectMapper
    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    private val logger = LoggerFactory.getLogger(PaymentControllerTest::class.java)

    @BeforeEach
    fun cleanBefore() {
        paymentRepository.deleteAll()
    }

    @AfterEach
    fun cleanAfter() {
        paymentRepository.deleteAll()
    }

    val paymentOrderCreateDTO = PaymentOrderCreateDTO(
        reservationId = 1L,
        amount = 1297.45,
        userId = 5L,
        billingAddress = "via roma 13",
        country = "ITalia",
        zipCode = "12345"
    )

    fun createPaymentOrder(paymentOrderCreateDTO: PaymentOrderCreateDTO): String {
        val result = mockMvc.post("$baseUrl") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(paymentOrderCreateDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
        }.andReturn()

        val url = result.response.contentAsString
        val values = url.split("=")
        return values[1]
    }

    @Test
    fun `createPaymentOrder - success`() {
        val urlPattern = "https://www.sandbox.paypal.com/checkoutnow\\?token=[A-Za-z0-9]+"
        val result = mockMvc.post("$baseUrl") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(paymentOrderCreateDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
        }.andReturn()
        assertTrue(result.response.contentAsString.matches(Regex(urlPattern)))
    }

    @Test
    fun `createPaymentOrder - 400 Bad Request Invalid input`() {
        val invalidPaymentOrderCreateDTO = paymentOrderCreateDTO.copy(amount = -10.98)
        mockMvc.post("$baseUrl") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(invalidPaymentOrderCreateDTO)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `capturePaypalOrder - success`() {
        val token = createPaymentOrder(paymentOrderCreateDTO)

        mockMvc.patch("$baseUrl/payments/paypal/capture") {
            contentType = MediaType.APPLICATION_JSON
            param("token", token)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { string("Success")}
        }.andReturn()
    }

    @Test
    fun `cancelPaypalOrder - success`() {
        // TODO
    }

    @Test
    fun `getPaypalOrderDetails - success`() {
        createPaymentOrder(paymentOrderCreateDTO)
        val orderId = paymentRepository.findByReservationId(paymentOrderCreateDTO.reservationId)?.toDTO()?.paypalOrderId

        mockMvc.get("$baseUrl/payments/paypal/$orderId") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON)}
            jsonPath("$.purchase_units[0].amount.value") { value("1297.45")}
        }
    }

    @Test
    fun `getPaypalOrderDetails - 404 Not Found for PayPal orderId`() {
        createPaymentOrder(paymentOrderCreateDTO)
        var orderId = paymentRepository.findByReservationId(paymentOrderCreateDTO.reservationId)?.toDTO()?.paypalOrderId
        orderId += 1

        mockMvc.get("$baseUrl/payments/paypal/$orderId") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `getPaymentSummary - success`() {
        createPaymentOrder(paymentOrderCreateDTO)
        val reservationId = paymentRepository.findByReservationId(paymentOrderCreateDTO.reservationId)?.toDTO()?.reservationId

        mockMvc.get("$baseUrl/payments/$reservationId/summary") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON)}
            jsonPath("$.amount") { value("1297.45")}
        }
    }

    @Test
    fun `getPaymentSummary - 404 Not Found for non-existent reservationId`() {
        createPaymentOrder(paymentOrderCreateDTO)
        var reservationId = paymentRepository.findByReservationId(paymentOrderCreateDTO.reservationId)?.toDTO()?.reservationId
        reservationId = reservationId!! + 1

        mockMvc.get("$baseUrl/payments/$reservationId/summary") {
            accept(MediaType.APPLICATION_JSON)
        }.andExpect {
            status { isNotFound() }
        }
    }

}