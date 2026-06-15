//package org.wa2.paymentservice.services
//
//import com.paypal.sdk.PaypalServerSdkClient
//import com.paypal.sdk.http.response.ApiResponse
//import com.paypal.sdk.models.Address
//import com.paypal.sdk.models.Order
//import com.paypal.sdk.models.Payer
//import io.mockk.*
//import org.assertj.core.api.Assertions
//import org.junit.jupiter.api.Test
//
//import org.junit.jupiter.api.Assertions.*
//import org.mockito.Mockito.mock
//import org.mockito.Mockito.`when`
//import org.wa2.paymentservice.dtos.PaymentOrderCreateDTO
//import org.wa2.paymentservice.dtos.PaymentSummaryDTO
//import org.wa2.paymentservice.dtos.toPaymentSummaryDTO
//import org.wa2.paymentservice.entities.PaymentOrder
//import org.wa2.paymentservice.enums.PaymentStatus
//import org.wa2.paymentservice.exceptions.PayPalException
//import org.wa2.paymentservice.exceptions.PaypalAPIException
//import org.wa2.paymentservice.exceptions.TokenNotFoundException
//import org.wa2.paymentservice.outbox.PaypalOutboxService
//import org.wa2.paymentservice.paypal.PayPalService
//import org.wa2.paymentservice.repositories.PaymentRepository
//import kotlin.test.assertFailsWith
//
//class PaymentServiceImplTest {
//
//    fun createTestPaymentOrderCreateDTO(): PaymentOrderCreateDTO {
//        return PaymentOrderCreateDTO(
//            reservationId = 1L,
//            amount = 1200.75,
//            userId = 30L,
//            billingAddress = "via roma 13",
//            country = "ITalia",
//            zipCode = "12345"
//        )
//    }
//
//    fun createTestPaymentOrder(): PaymentOrder{
//        return PaymentOrder(
//            reservationId = 1L,
//            amount = 1200.75
//        )
//    }
//
//    fun createTestPaymentSummaryDTO(): PaymentSummaryDTO{
//        return PaymentSummaryDTO(
//            amount = 1200.75,
//            paymentStatus = "PENDING",
//            billingAddress = "No billing address provided",
//            country = "No country provided",
//            zipCode = "No zip code provided",
//            paymentSystem = "No payment system provided",
//        )
//    }
//
//
//    val currency = "EUR"
//    val returnUrl = "\${paypal.return-url}"
//    val cancelUrl = "\${paypal.cancel-url}"
//
//
//    /**
//     * createOrder
//     */
//    @Test
//    fun `createOrder - should create an order`() {
//        // ARRANGE
//        val paymentOrderCreateDTO = createTestPaymentOrderCreateDTO()
//        val order = mockk<Order>(relaxed = true)
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every {payPalService.createOrder(paymentOrderCreateDTO)} returns order
//        every {paymentRepository.save(any())} returnsArgument 0
//        // ACT
//
//        val res = service.createOrder(paymentOrderCreateDTO)
//
//        // ASSERT
//        assertEquals(order, res)
//        verifySequence {
//            payPalService.createOrder(paymentOrderCreateDTO)
//            paymentRepository.save(any())
//        }
//
//    }
//
//    @Test
//    fun `createOrder - should throw PayPalException since payPalService returns null`() {
//        // ARRANGE
//        val paymentOrderCreateDTO = createTestPaymentOrderCreateDTO()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every {payPalService.createOrder(paymentOrderCreateDTO)} returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<PayPalException> {
//            service.createOrder(paymentOrderCreateDTO)
//        }
//        Assertions.assertThat(exception.message).contains("Failed to create PayPal order: Failed to create PayPal order")
//        verify (exactly = 1){
//            payPalService.createOrder(paymentOrderCreateDTO)
//        }
//        verify {
//            paymentRepository wasNot Called
//        }
//    }
//
//
//    @Test
//    fun `createOrder - should throw PayPalException since paymentRepository throws an exception`() {
//        // ARRANGE
//        val paymentOrderCreateDTO = createTestPaymentOrderCreateDTO()
//        val order = mockk<Order>(relaxed = true)
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every {payPalService.createOrder(paymentOrderCreateDTO)} returns order
//        every {paymentRepository.save(any())} throws RuntimeException("DB is down")
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<PayPalException> {
//            service.createOrder(paymentOrderCreateDTO)
//        }
//        assertTrue(exception.message!!.contains("Failed to create PayPal order: DB is down"))
//        verifySequence {
//            payPalService.createOrder(paymentOrderCreateDTO)
//            paymentRepository.save(any())
//        }
//    }
//
//    /**
//     * captureOrder
//     */
//    @Test
//    fun `captureOrder - should return the order captured`() {
//        // ARRANGE
//        val token : String = "object123"
//        val paymentOrder = createTestPaymentOrder()
//
//        val mockOrder = Order().apply {
//            payer = Payer().apply {
//                payerId = "payer123"
//                address = Address().apply {
//                    addressLine1 = "Via Roma 1"
//                    countryCode = "IT"
//                    postalCode = "00100"
//                }
//            }
//        }
//        val mockApiResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns paymentOrder
//        every { payPalClient.ordersController.getOrder(any()) } returns mockApiResponse
//        `when` ( mockApiResponse.result ).thenReturn(mockOrder)
//        every { payPalOutboxService.createPayPalCaptureEvent(token, any(), paymentOrder.reservationId, "CAPTURED") } returnsArgument 0
//
//        // ACT
//        val order = service.captureOrder(token)
//
//        // ASSERT
//        kotlin.test.assertEquals("payer123", order.payer.payerId)
//        kotlin.test.assertEquals("Via Roma 1", order.payer.address.addressLine1)
//        kotlin.test.assertEquals("00100", order.payer.address.postalCode)
//        kotlin.test.assertEquals("IT", order.payer.address.countryCode)
//
//        verifySequence {
//            paymentRepository.findByPaypalOrderId(token)
//            payPalClient.ordersController.getOrder(any())
//            payPalOutboxService.createPayPalCaptureEvent(token, any(), paymentOrder.reservationId, "CAPTURED")
//        }
//    }
//
//    @Test
//    fun `captureOrder - should return TokenNotFoundException if order is null`() {
//        // ARRANGE
//        val token : String = "object123"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<TokenNotFoundException> {
//            service.captureOrder(token)
//        }
//        Assertions.assertThat(exception.message).contains("Token not found")
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//        verify {
//            payPalClient wasNot Called
//            payPalOutboxService wasNot Called
//        }
//    }
//
//    @Test
//    fun `captureOrder - should return PayPalException when there is a failure with the PayPal API`() {
//        // ARRANGE
//        val token : String = "object123"
//        val paymentOrder = createTestPaymentOrder()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns paymentOrder
//        every { payPalClient.ordersController.getOrder(any()) } throws RuntimeException("API down")
//        every { payPalOutboxService.createPayPalCaptureEvent(token, any(), paymentOrder.reservationId, "FAILED") } returnsArgument 0
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<PayPalException> {
//            service.captureOrder(token)
//        }
//        Assertions.assertThat(exception.message).contains("Failed to capture PayPal order: API down")
//
//        verifySequence {
//            paymentRepository.findByPaypalOrderId(token)
//            payPalClient.ordersController.getOrder(any())
//            payPalOutboxService.createPayPalCaptureEvent(token, any(), paymentOrder.reservationId, "FAILED")
//        }
//    }
//
//
//    /**
//     * setCompleted
//     */
//    @Test
//    fun `setCompleted - should complete the order`() {
//        // ARRANGE
//        val token : String = "object123"
//        val paymentSystem : String = "VISA"
//        val paymentOrder = createTestPaymentOrder()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns paymentOrder
//
//        // ACT
//        service.setCompleted(token, paymentSystem)
//
//        // ASSERT
//        assertEquals(PaymentStatus.COMPLETED.value, paymentOrder.status)
//        assertEquals(paymentSystem, paymentOrder.paymentSystem)
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//
//    }
//
//    @Test
//    fun `setCompleted - should throw TokenNotFoundException since paypal order is null`() {
//        // ARRANGE
//        val token : String = "object123"
//        val paymentSystem : String = "VISA"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<TokenNotFoundException> {
//            service.setCompleted(token, paymentSystem)
//        }
//        Assertions.assertThat(exception.message).contains("Token not found")
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//    }
//
//    /**
//     * setCancelled
//     */
//    @Test
//    fun `setCancelled - should cancel the order`() {
//        // ARRANGE
//        val token : String = "object123"
//        val paymentOrder = createTestPaymentOrder()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns paymentOrder
//
//        // ACT
//        service.setCancelled(token)
//
//        // ASSERT
//        assertEquals(PaymentStatus.CANCELLED.value, paymentOrder.status)
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//
//    }
//
//    @Test
//    fun `setCancelled - should throw TokenNotFoundException since paypal order is null`() {
//        // ARRANGE
//        val token : String = "object123"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<TokenNotFoundException> {
//            service.setCancelled(token)
//        }
//        Assertions.assertThat(exception.message).contains("Token not found")
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//    }
//
//    /**
//     * setPaid
//     */
//    @Test
//    fun `setPaid - should paid the order`() {
//        // ARRANGE
//        val token : String = "object123"
//        val paymentOrder = createTestPaymentOrder()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns paymentOrder
//
//        // ACT
//        service.setPaid(token)
//
//        // ASSERT
//        assertEquals(PaymentStatus.PAID.value, paymentOrder.status)
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//    }
//
//    @Test
//    fun `setPaid - should throw TokenNotFoundException since paypal order is null`() {
//        // ARRANGE
//        val token : String = "object123"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(token) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<TokenNotFoundException> {
//            service.setPaid(token)
//        }
//        Assertions.assertThat(exception.message).contains("Token not found")
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(token)
//        }
//    }
//
//
//    /**
//     * getOrderByPaypalId
//     */
//    @Test
//    fun `getOrderByPaypalId - should return the order`() {
//        // ARRANGE
//        val id : String = "object123"
//        val paymentOrder = createTestPaymentOrder()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(id) } returns paymentOrder
//
//        // ACT
//        val paymentOrderDTO = service.getOrderByPaypalId(id)
//
//        // ASSERT
//        assertEquals(paymentOrder.reservationId, paymentOrderDTO?.reservationId)
//        assertEquals("CREATED", paymentOrderDTO?.status)
//        assertEquals(paymentOrder.amount, paymentOrderDTO?.amount)
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(id)
//        }
//    }
//
//    @Test
//    fun `getOrderByPaypalId - should return TokenNotFoundException since paypal order is null`() {
//        // ARRANGE
//        val id : String = "object123"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByPaypalOrderId(id) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<TokenNotFoundException> {
//            service.getOrderByPaypalId(id)
//        }
//        assertTrue(exception.message!!.contains("token not found"))
//        verify (exactly = 1) {
//            paymentRepository.findByPaypalOrderId(id)
//        }
//    }
//
//    /**
//     * getPaymentSummary
//     */
//    @Test
//    fun `getPaymentSummary - should return the summary`() {
//        // ARRANGE
//        val reservationId : Long = 1L
//        val paymentOrder = createTestPaymentOrder()
//        val paymentSummary = paymentOrder.toPaymentSummaryDTO()
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByReservationId(reservationId) } returns paymentOrder
//
//        // ACT
//        val paymentSummaryDTO = service.getPaymentSummary(reservationId)
//
//        // ASSERT
//        assertEquals(paymentSummary.amount, paymentSummaryDTO.amount)
//        assertEquals(paymentSummary.paymentStatus, paymentSummaryDTO.paymentStatus)
//        assertEquals(paymentSummary.country, paymentSummaryDTO.country)
//        verify (exactly = 1) {
//            paymentRepository.findByReservationId(reservationId)
//        }
//
//    }
//
//    @Test
//    fun `getPaymentSummary - should return TokenNotFoundException since reservation is null`() {
//        // ARRANGE
//        val reservationId : Long = 1L
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { paymentRepository.findByReservationId(reservationId) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<TokenNotFoundException> {
//            service.getPaymentSummary(reservationId)
//        }
//        assertTrue(exception.message!!.contains("Token not found"))
//        verify (exactly = 1) {
//            paymentRepository.findByReservationId(reservationId)
//        }
//    }
//
//
//    /**
//     * getOrderDetails
//     */
//    @Test
//    fun `getOrderDetails - should return the order details`() {
//        // ARRANGE
//        val orderId : String = "object123"
//        val mockOrder = Order().apply {
//            payer = Payer().apply {
//                payerId = "payer123"
//                address = Address().apply {
//                    addressLine1 = "Via Roma 1"
//                    countryCode = "IT"
//                    postalCode = "00100"
//                }
//            }
//        }
//        val mockApiResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { payPalClient.ordersController.getOrder(any()) } returns mockApiResponse
//        `when` ( mockApiResponse.result ).thenReturn(mockOrder)
//
//        // ACT
//        val order = service.getOrderDetails(orderId)
//
//        // ASSERT
//        assertEquals(mockOrder.payer.payerId, order.payer.payerId)
//        assertEquals(mockOrder.payer.address.addressLine1, order.payer.address.addressLine1)
//        assertEquals(mockOrder.payer.address.postalCode, order.payer.address.postalCode)
//        assertEquals(mockOrder.payer.address.countryCode, order.payer.address.countryCode)
//
//        verify (exactly = 1) {
//            payPalClient.ordersController.getOrder(any())
//        }
//    }
//
//    @Test
//    fun `getOrderDetails - should return PaypalAPIException since paypal order is null`() {
//        // ARRANGE
//        val orderId : String = "object123"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { payPalClient.ordersController.getOrder(any()) } returns null
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<PaypalAPIException> {
//            service.getOrderDetails(orderId)
//        }
//        assertTrue(exception.message!!.contains("Failed to get PayPal order details"))
//        verify (exactly = 1) {
//            payPalClient.ordersController.getOrder(any())
//        }
//    }
//
//    @Test
//    fun `getOrderDetails - should return PayPalException since there is a paypal API error`() {
//        // ARRANGE
//        val orderId : String = "object123"
//
//        val paymentRepository : PaymentRepository = mockk<PaymentRepository>()
//        val payPalClient : PaypalServerSdkClient = mockk<PaypalServerSdkClient>()
//        val payPalOutboxService : PaypalOutboxService = mockk<PaypalOutboxService>()
//        val payPalService: PayPalService = mockk<PayPalService>()
//
//        val service = PaymentServiceImpl(paymentRepository, payPalOutboxService, payPalClient, payPalService, currency, returnUrl, cancelUrl)
//        every { payPalClient.ordersController.getOrder(any()) } throws RuntimeException("Paypal API error")
//
//        // ACT & ASSERT
//        val exception = assertFailsWith<PayPalException> {
//            service.getOrderDetails(orderId)
//        }
//        assertTrue(exception.message!!.contains("Failed to get PayPal order details: Paypal API error"))
//        verify (exactly = 1) {
//            payPalClient.ordersController.getOrder(any())
//        }
//    }
//}