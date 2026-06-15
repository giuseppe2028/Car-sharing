package org.wa2.paymentservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.*
import org.wa2.paymentservice.dtos.PaymentOrderCreateDTO
import org.wa2.paymentservice.services.PaymentService
import org.springframework.http.ResponseEntity
import org.wa2.paymentservice.dtos.PaymentSummaryDTO
import org.wa2.paymentservice.exceptions.PayPalException


import java.net.URI
@RestController
@RequestMapping("/api/v1/orders")
class PaymentController(
    private val paymentService: PaymentService,
) {

    private val logger = LoggerFactory.getLogger(PaymentController::class.java)
/*
    @Operation(summary = "Get payment order by ID")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Payment order found"),
        ApiResponse(responseCode = "404", description = "Payment order not found")
    ])
    @GetMapping("/{orderId}")
    fun getPaymentOrderById(@PathVariable orderId: Long): PaymentOrderDTO {
        logger.info("GET /api/v1/orders/$orderId - Fetching payment order")
        return paymentService.getPaymentOrderById(orderId)
    }*/

    @Operation(summary = "Create new payment order")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "400", description = "Invalid input"),
        ApiResponse(responseCode = "404", description = "Billing details not found"),
        ApiResponse(responseCode = "500", description = "Internal server error")
    ])
    @PostMapping
    fun createPaymentOrder(@Valid @RequestBody paymentOrderCreateDTO: PaymentOrderCreateDTO): String {

        logger.info("POST /api/v1/orders - Creating payment order")
        val order = paymentService.createOrder(paymentOrderCreateDTO)
//        println("ORDINE: $order")
//        println("URL: ${order.links!![1].href}")
        return order.links!![1].href
    }

    /**
     * Endpoint chiamato da PayPal dopo che l'utente ha approvato il pagamento
     */
    @Operation(summary = "Capture Paypal order")
    @PatchMapping("/payments/paypal/capture")
    fun capturePaypalOrder(
        @RequestParam("token") token: String,
    ): ResponseEntity<Any> {
        return try {

            val capturedOrder = paymentService.captureOrder(token)
            logger.info("Captured Order: $capturedOrder")

            ResponseEntity.ok("Success")
        } catch (e: PayPalException) {
            logger.error("Failed to capture PayPal order", e)
            val errorMessage = e.message?.replace(" ", "+") ?: "Unknown+error"
            ResponseEntity.ok("Failed")
        }
    }

    /**
     * Endpoint chiamato da PayPal quando l'utente annulla il pagamento
     */
    @Operation(summary = "Cancel PayPal order")
    @GetMapping("/payments/paypal/cancel")
    fun cancelPaypalOrder(
        @RequestParam("token") token: String
    ): ResponseEntity<Any> {
        logger.info("GET /api/v1/orders/payments/paypal/cancel - PayPal payment cancelled for token: $token")
        val cancelRedirectUrl = URI("/payment-cancelled?token=$token")
        return ResponseEntity.status(302).location(cancelRedirectUrl).build()
    }

    /**
     * Endpoint per ottenere i dettagli di un ordine PayPal (utile per debugging)
     */
    // 200 - ok, 404 - not found
    @Operation(summary = "Get PayPal order details")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "400", description = "Invalid input"),
        ApiResponse(responseCode = "500", description = "Internal server error")
    ])
    @GetMapping("/payments/paypal/{orderId}")
    fun getPaypalOrderDetails(@PathVariable orderId: String): ResponseEntity<Any> {
        logger.info("GET /api/v1/orders/payments/paypal/$orderId - Fetching PayPal order details")

        return try {
            val orderDetails = (paymentService as? org.wa2.paymentservice.services.PaymentServiceImpl)?.getOrderDetails(orderId)
            ResponseEntity.ok(orderDetails)
        } catch (e: PayPalException) {
            logger.error("Failed to get PayPal order details", e)
            ResponseEntity.badRequest().body(mapOf("error" to (e.message ?: "Unknown error")))
        }
    }


    // 200 - ok, 404 - not found
    @Operation(summary = "Get payment summary")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "ResrvationsId not found"),
        ApiResponse(responseCode = "500", description = "Internal server error")
    ])
    @GetMapping("/payments/{reservationId}/summary")
    fun getPaymentSummary(
        @PathVariable reservationId: Long
    ):PaymentSummaryDTO  {

        logger.info("GET /api/v1/orders/payments/$reservationId/summary - Fetching payment summary for reservation ID: $reservationId")
        return paymentService.getPaymentSummary(reservationId)

        }
    }
