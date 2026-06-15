package org.wa2.paymentservice

import com.paypal.sdk.models.Order
import com.paypal.sdk.models.OrderStatus
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.openqa.selenium.By
import org.openqa.selenium.chrome.ChromeDriver
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestTemplate
import org.wa2.paymentservice.dtos.PaymentOrderCreateDTO
import org.wa2.paymentservice.dtos.PaymentSummaryDTO
import org.wa2.paymentservice.dtos.toPaymentSummaryDTO
import org.wa2.paymentservice.integration.IntegrationTest
import org.wa2.paymentservice.repositories.PaymentRepository
import kotlin.test.assertEquals
import kotlin.test.assertTrue


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PaymentServiceE2E:IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    private fun getBaseUrl() = "http://localhost:$port/api/v1"

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @BeforeEach
    fun cleanBefore() {
        paymentRepository.deleteAll()
    }

    private val testPaymentOrder = PaymentOrderCreateDTO(
        reservationId = 123L,
        amount = 150.0,
        userId = 456L,
        billingAddress = "via roma 13",
        country = "ITalia",
        zipCode = "12345"
    )

    private val testPaymentOrder2 = PaymentOrderCreateDTO(
        reservationId = 124L,
        amount = 150.0,
        userId = 456L,
        billingAddress = "via roma 13",
        country = "ITalia",
        zipCode = "12345"
    )

    @Test
    @Transactional
    fun `create payment order - success`() {

        val url = "${getBaseUrl()}/orders"

        val response = restTemplate.postForEntity(
            url,
            testPaymentOrder,
            String::class.java
        )
        assertEquals(HttpStatus.OK, response.statusCode)
        assertTrue { response.body!!.startsWith("http") }
    }

    @Test
    @Transactional
    fun `create payment order - 400 invalid input`() {

        val url = "${getBaseUrl()}/orders"

        val testPaymentOrder1 = testPaymentOrder.copy(amount = -1.0)

        val response = restTemplate.postForEntity(
            url,
            testPaymentOrder1,
            String::class.java
        )
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        println(response.body)
        assertTrue { response.body!!.contains("Invalid request content.") }
    }


//    @Test
//    @Transactional
//    fun `cancel paypal order - success`() {
//
//        //create the order:
//        val url = "${getBaseUrl()}/orders"
//        restTemplate.postForEntity(
//            url,
//            testPaymentOrder,
//            String::class.java
//        )
//
//        //take the token:
//        val token = paymentRepository.findByReservationId(testPaymentOrder.reservationId)?.paypalOrderId
//        print("token"+token)
//        val order = paymentRepository.findAll()
//        print(order)
//        //cancel the order
//        val patchUrl = "${getBaseUrl()}/orders/payments/paypal/cancel?token=$token"
//        val entity = restTemplate.exchange(
//            patchUrl,
//            HttpMethod.POST,
//            null, // Nessun body
//            String::class.java
//        )
//
//        assertEquals(HttpStatus.PERMANENT_REDIRECT, entity.statusCode)
//
//
//    }


    @Test
    @Transactional
    fun `get Paypal Order Details - success`() {

        //create the order:
        val url = "${getBaseUrl()}/orders"
        restTemplate.postForEntity(
            url,
            testPaymentOrder,
            String::class.java
        )
        val token = paymentRepository.findByReservationId(testPaymentOrder.reservationId)?.paypalOrderId

        //get the order
        val getUrl = "${getBaseUrl()}/orders/payments/paypal/$token"
        val response = restTemplate.getForEntity(
            getUrl,
            Order::class.java
        )
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals( OrderStatus.CREATED,response.body!!.status)
        assertEquals(token,response.body!!.id)
    }

    @Test
    @Transactional
    fun `get Paypal Order Details - 500 error`() {

        //create the order:
        val url = "${getBaseUrl()}/orders"
        restTemplate.postForEntity(
            url,
            testPaymentOrder,
            String::class.java
        )
        val token = paymentRepository.findByReservationId(testPaymentOrder.reservationId)?.paypalOrderId

        //get the order
        val getUrl = "${getBaseUrl()}/orders/payments/paypal/1"
        val response = restTemplate.getForEntity(
            getUrl,
            Order::class.java
        )
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)

    }

    @Test
    @Transactional
    fun `getPaymentSummary - 200`() {

        //create the order:
        val url = "${getBaseUrl()}/orders"
        restTemplate.postForEntity(
            url,
            testPaymentOrder2,
            String::class.java
        )

        //get the order
        val getUrl = "${getBaseUrl()}/orders/payments/${testPaymentOrder2.reservationId}/summary"
        val response = restTemplate.getForEntity(
            getUrl,
            PaymentSummaryDTO::class.java
        )
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(150.0,response.body!!.amount)
    }

    @Test
    @Transactional
    fun `getPaymentSummary - 404 Not Found`() {

        //create the order:
        val url = "${getBaseUrl()}/orders"
        restTemplate.postForEntity(
            url,
            testPaymentOrder,
            String::class.java
        )
        val token = paymentRepository.findByReservationId(testPaymentOrder.reservationId)?.paypalOrderId

        //get the order
        val getUrl = "${getBaseUrl()}/orders/payments/${testPaymentOrder.reservationId+2}/summary"
        val response = restTemplate.getForEntity(
            getUrl,
            String::class.java
        )
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @Transactional
    fun `capture order - success`(){

        //create the order:
        val url = "${getBaseUrl()}/orders"
        val urlResponse = restTemplate.postForEntity(
            url,
            testPaymentOrder,
            String::class.java
        )
        val token = paymentRepository.findByReservationId(testPaymentOrder.reservationId)?.paypalOrderId

        val driver = ChromeDriver()
        driver.get(urlResponse.body!!)

        //Login PayPal Sandbox
        driver.findElement(By.id("email")).sendKeys("prova@polito.com ")
        driver.findElement(By.id("btnNext")).click()
        Thread.sleep(3000)
        driver.findElement(By.id("password")).sendKeys("Group02!")
        driver.findElement(By.id("btnLogin")).click()
        Thread.sleep(8000)
        driver.findElement(By.id("payment-submit-btn")).click()



        val captureUrl = "${getBaseUrl()}/orders/payments/paypal/capture?token=$token"
        print("base url: $captureUrl")
        val response = restTemplate.patchForObject(
            captureUrl,
            null,
            String::class.java
        )
        assertEquals("Success", response)
        driver.quit()
    }

}
