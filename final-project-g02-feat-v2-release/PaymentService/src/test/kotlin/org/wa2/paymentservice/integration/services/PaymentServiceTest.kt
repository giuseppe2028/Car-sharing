package org.wa2.paymentservice.integration.services

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.controllers.OrdersController
import com.paypal.sdk.http.response.ApiResponse
import com.paypal.sdk.models.*
import io.mockk.MockKAnnotations
import io.mockk.verify
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito
import org.mockito.Mockito.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.wa2.paymentservice.integration.IntegrationTest
import org.wa2.paymentservice.dtos.PaymentOrderCreateDTO
import org.wa2.paymentservice.entities.PaymentOrder
import org.wa2.paymentservice.enums.Currency
import org.wa2.paymentservice.exceptions.PayPalException
import org.wa2.paymentservice.exceptions.TokenNotFoundException
import org.wa2.paymentservice.outbox.PaypalOutboxService
import org.wa2.paymentservice.paypal.PayPalService
import org.wa2.paymentservice.repositories.PaymentRepository
import org.wa2.paymentservice.services.PaymentService
import org.wa2.paymentservice.services.PaymentServiceImpl
import kotlin.test.assertEquals
import kotlin.test.assertTrue


@SpringBootTest
@Transactional
class PaymentServiceTest : IntegrationTest() {

    @MockBean
    private lateinit var payPalService: PayPalService

    @MockBean
    private lateinit var payPalClient: PaypalServerSdkClient

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    @Autowired
    private lateinit var paymentService: PaymentService

    @MockBean
    private lateinit var payPalOutboxService: PaypalOutboxService

    @Autowired
    private lateinit var paymentServiceImpl: PaymentServiceImpl



    private val createOrderDTO = PaymentOrderCreateDTO(
        reservationId = 123L,
        amount = 99.99,
        userId = 456L,
        billingAddress = "via roma 13",
        country = "ITalia",
        zipCode = "12345"
    )

    val mockApiResponse = Mockito.mock(ApiResponse::class.java) as ApiResponse<Order>

    private val paymentOrder = PaymentOrder(
        reservationId = createOrderDTO.reservationId,
        amount = createOrderDTO.amount,
        currency = Currency.EUR,
        paypalOrderId = "ORDER12345",
        customerId = createOrderDTO.userId,
        status = "CREATED",
        billingAddress = "via roma 13",
        country = "ITalia",
        zipCode = "12345"
    )

    private val createOder:(PaymentOrder)->PaymentOrder = { paymentOrder ->
        paymentRepository.save(
            paymentOrder
        )
    }

    private val mockOrder = Order().apply {
        id = "ORDER12345"
        status = OrderStatus.CREATED
        intent = CheckoutPaymentIntent.CAPTURE
        purchaseUnits = listOf(
            PurchaseUnit().apply {
                referenceId = "default"
                amount = AmountWithBreakdown().apply {
                    currencyCode = "USD"
                    value = "150.00"
                    breakdown = AmountBreakdown().apply {
                        itemTotal = Money().apply {
                            currencyCode = "USD"
                            value = "150.00"
                        }
                    }
                }
                items = listOf(
                    Item().apply {
                        name = "ReservationID123"
                        unitAmount = Money().apply {
                            currencyCode = "USD"
                            value = "150.00"
                        }
                        quantity = "1"
                    }
                )
            }
        )
        links = listOf(
            LinkDescription().apply {
                href = "https://www.paypal.com/checkoutnow?token=ORDER12345"
                rel = "approve"
                method = LinkHttpMethod.GET
            },
            LinkDescription().apply {
                href = "https://api.paypal.com/v2/checkout/orders/ORDER12345"
                rel = "self"
                method = LinkHttpMethod.GET
            }
        )
    }

    @BeforeEach
    fun setupBefore() {
        paymentRepository.deleteAll()
    }

    @Test
    fun `createOrder - success`() {

        `when`(payPalService.createOrder(createOrderDTO)).thenReturn(mockOrder)

        val order = paymentService.createOrder(createOrderDTO)

        assertEquals(mockOrder.id, order.id)
        assertEquals(mockOrder.intent, order.intent)

        val payment = paymentRepository.findByPaypalOrderId(mockOrder.id)
        val payment2 = paymentRepository.findAll()
        print(payment)
        print(payment2)
        assertEquals("CREATED", payment?.status)
        assertEquals(createOrderDTO.userId, payment?.customerId)

    }

    @Test
    fun `createOrder - throw PayPalException`() {

        `when`(payPalService.createOrder(createOrderDTO)).thenReturn(null)

        assertThrows<PayPalException> {
            paymentService.createOrder(createOrderDTO)
        }
    }

    @Test
    fun `captureOrder - success`() {

        createOder(paymentOrder)


        val ordersController = mock(OrdersController::class.java)

        `when`(payPalClient.ordersController).thenReturn(ordersController)

        val mockOrder = Order().apply {
            payer = Payer().apply {
                payerId = "payer123"
                address = Address().apply {
                    addressLine1 = "via roma 13"
                    countryCode = "ITalia"
                    postalCode = "12345"
                }
            }
        }
        val mockApiResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockApiResponse.result).thenReturn(mockOrder)

        `when`(ordersController.getOrder(any(GetOrderInput::class.java))).thenReturn(mockApiResponse)

        val order = paymentService.captureOrder("ORDER12345")


        assertEquals("payer123",order.payer.payerId)
        assertEquals("via roma 13",order.payer.address.addressLine1)
        assertEquals("12345",order.payer.address.postalCode)
        assertEquals("ITalia",order.payer.address.countryCode)

        //verify if the database was updated:
        val order1 = paymentRepository.findByPaypalOrderId("ORDER12345")

        assertEquals("PAID",order1?.status)
        assertEquals("via roma 13",order1?.billingAddress)
        assertEquals("12345",order1?.zipCode)
        assertEquals("ITalia",order1?.country)
        assertEquals(createOrderDTO.userId,order1?.customerId)

    }

    @Test
    fun `captureOrder - Token not found exception`() {
        createOder(paymentOrder)


        val ordersController = mock(OrdersController::class.java)

        `when`(payPalClient.ordersController).thenReturn(ordersController)

        val mockOrder = Order().apply {
            payer = Payer().apply {
                payerId = "payer123"
                address = Address().apply {
                    addressLine1 = "Via Roma 1"
                    countryCode = "IT"
                    postalCode = "00100"
                }
            }
        }
        val mockApiResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockApiResponse.result).thenReturn(mockOrder)

        `when`(ordersController.getOrder(any(GetOrderInput::class.java))).thenReturn(mockApiResponse)

        assertThrows<TokenNotFoundException> {
            paymentService.captureOrder("ORDER123451")
        }

    }

    @Test
    fun `captureOrder - PayPal exception results in PayPalException`() {

        createOder(paymentOrder)
        val token = "ORDER12345"

        val ordersController = mock(OrdersController::class.java)
        `when`(payPalClient.getOrdersController()).thenReturn(ordersController)
        `when`(ordersController.getOrder(any())).thenThrow(RuntimeException("PayPal error"))

        val exception = assertThrows<PayPalException> {
            paymentService.captureOrder(token)
        }

        assertTrue(exception.message!!.contains("Failed to capture PayPal order"))
        verify(payPalOutboxService).createPayPalCaptureEvent(token, "", 123L, "FAILED")
    }

    @Test
    fun `setCompleted - success`() {

        val token = "ORDER12345"
        createOder(paymentOrder)
        paymentService.setCompleted(token,"VISA")

        val payment = paymentRepository.findByPaypalOrderId(token)
        assertEquals("COMPLETED",payment?.status)
        assertEquals("VISA",payment?.paymentSystem)

    }

    @Test
    fun `setCompleted - Token Not Found Exception`() {
        print(paymentRepository.findAll())
        val token = "ORDER12345"
        assertThrows<TokenNotFoundException> {
            paymentService.setCompleted(token,"VISA")
        }
    }

    @Test
    fun `setCancelled - success`() {

        val token = "ORDER12345"
        createOder(paymentOrder)
        paymentService.setCancelled(token)

        val payment = paymentRepository.findByPaypalOrderId(token)
        assertEquals("CANCELLED",payment?.status)

    }


    @Test
    fun `setCancelled - Token Not Found Exception`() {
        val token = "ORDER12345"
        assertThrows<TokenNotFoundException> {
            paymentService.setCancelled(token)
        }
    }

    @Test
    fun `setPaid - success`() {

        val token = "ORDER12345"
        createOder(paymentOrder)
        paymentService.setPaid(token)

        val payment = paymentRepository.findByPaypalOrderId(token)
        assertEquals("PAID",payment?.status)

    }

    @Test
    fun `setPaid - Token Not Found Exception`() {
        val token = "ORDER12345"
        assertThrows<TokenNotFoundException> {
            paymentService.setPaid(token)
        }
    }

    @Test
    fun `getOrderByPaypalId - success`() {

        createOder(paymentOrder)

        val payment = paymentService.getOrderByPaypalId("ORDER12345")

        assertEquals(123L,payment?.reservationId)
        assertEquals("CREATED",payment?.status)
        assertEquals(99.99,payment?.amount)
    }

    @Test
    fun `getOrderByPaypalId - Token Not Found Exception`() {

        assertThrows<TokenNotFoundException> {
            paymentService.getOrderByPaypalId("ORDER123451")
        }
    }

    @Test
    fun `getPaymentSummary - success`() {
        createOder(paymentOrder.apply { billingAddress = null })

        val payment = paymentService.getPaymentSummary(123L)

        assertEquals(99.99,payment.amount)
        assertEquals("No billing address provided",payment.billingAddress)

    }

    @Test
    fun `getPaymentSummary - token not found exception`() {
        assertThrows<TokenNotFoundException> {
            paymentService.getPaymentSummary(123L)
        }
    }

    @Test
    fun `getOrderDetails - success`(){

        val token = "ORDER12345"

        createOder(paymentOrder)

        val ordersController = mock(OrdersController::class.java)

        `when`(payPalClient.ordersController).thenReturn(ordersController)

        val mockOrder = Order().apply {
            id = token
            payer = Payer().apply {
                payerId = "payer123"
                address = Address().apply {
                    addressLine1 = "Via Roma 1"
                    countryCode = "IT"
                    postalCode = "00100"
                }
            }
        }
        val mockApiResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockApiResponse.result).thenReturn(mockOrder)

        `when`(ordersController.getOrder(any(GetOrderInput::class.java))).thenReturn(mockApiResponse)

        val order = paymentServiceImpl.getOrderDetails(token)

        assertEquals(token,order.id)
        assertEquals("payer123",order.payer.payerId)
    }

    @Test
    fun `getOrderDetails - throws paypal exception`(){


        createOder(paymentOrder)
        val token = "ORDER12345"

        val ordersController = mock(OrdersController::class.java)
        `when`(payPalClient.getOrdersController()).thenReturn(ordersController)
        `when`(ordersController.getOrder(any())).thenThrow(RuntimeException("PayPal error"))

        val exception = assertThrows<PayPalException> {
            paymentServiceImpl.getOrderDetails(token)
        }

        assertTrue(exception.message!!.contains("Failed to get PayPal order details:"))
    }

    }
