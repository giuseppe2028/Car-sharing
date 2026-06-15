package org.wa2.paymentservice.services

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.exceptions.ApiException
import com.paypal.sdk.models.*
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.wa2.paymentservice.dtos.*
import org.wa2.paymentservice.entities.PaymentOrder
import org.wa2.paymentservice.enums.Currency
import org.wa2.paymentservice.enums.PaymentStatus
import org.wa2.paymentservice.events.PaymentStatusChanged
import org.wa2.paymentservice.exceptions.PayPalException
import org.wa2.paymentservice.exceptions.PaypalAPIException
import org.wa2.paymentservice.exceptions.TokenNotFoundException
import org.wa2.paymentservice.outbox.PaypalOutboxService
import org.wa2.paymentservice.paypal.PayPalService
import org.wa2.paymentservice.repositories.PaymentRepository


@Service
@Validated
class PaymentServiceImpl(
    private val paymentRepository: PaymentRepository,
    private val payPalOutboxService: PaypalOutboxService,
    private val payPalClient: PaypalServerSdkClient,
    private val payPalService: PayPalService,
    private val paymentEventPublisher: PaymentEventPublisher,
    @Value("\${paypal.currency}") private val currency: String,
    @Value("\${paypal.return-url}") private val returnUrl :String,
    @Value("\${paypal.cancel-url}") private val cancelUrl : String,

    ) :     PaymentService {

    private val logger = LoggerFactory.getLogger(PaymentServiceImpl::class.java)


    /**
     * Creates a PayPal order for cart checkout and returns the order object
     * which contains the approval URL to redirect the user to PayPal
     */
    @Transactional
    override fun createOrder(paymentOrderCreateDTO:PaymentOrderCreateDTO): Order {

        try {
            val order = payPalService.createOrder(paymentOrderCreateDTO) ?: throw PayPalException("Failed to create PayPal order")
            logger.info("DDDD - ${paymentOrderCreateDTO}")
            paymentRepository.save(
                PaymentOrder(
                    reservationId = paymentOrderCreateDTO.reservationId,
                    amount = paymentOrderCreateDTO.amount,
                    currency = Currency.valueOf(currency),
                    paypalOrderId = order.id,
                    customerId = paymentOrderCreateDTO.userId,
                    status = PaymentStatus.CREATED.value,
                    billingAddress = paymentOrderCreateDTO.billingAddress,
                    country = paymentOrderCreateDTO.country,
                    zipCode = paymentOrderCreateDTO.zipCode,
                )
            )
            logger.info("Create Paypal order")
            return order
        } catch (e: Exception) {
            logger.error("Failed to create PayPal order", e)
            throw PayPalException("Failed to create PayPal order: ${e.message}", e)
        }
    }


    /**
     * Captures payment for an approved order.
     * This method is called after the user approves the payment on PayPal and is redirected back.
     */
    override fun captureOrder(token: String): Order {
        logger.info("Capturing PayPal order with token: $token")
         // First look up the order to get the reservation ID
            // This needs to be outside the main try block so we have the reservation ID for error handling
            val order = paymentRepository.findByPaypalOrderId(token)
                ?: throw TokenNotFoundException("Token not found")

            val reservationId = order.reservationId

            try {
                val getOrderInput = GetOrderInput().apply {
                    id = token
                }

                val orderDetails = payPalClient.ordersController.getOrder(getOrderInput)

                logger.info("BILLING ADDRESS: ${orderDetails.result}")

                // Update the order status
                order.apply {
                    status = PaymentStatus.PAID.value
                }

                logger.info("Capturing PayPal order with token: $token ${orderDetails.result.payer.payerId} $reservationId")

                payPalOutboxService.createPayPalCaptureEvent(
                    token,
                    orderDetails.result.payer.payerId,
                    reservationId,
                    "CAPTURED"
                )

                return orderDetails.result
            } catch (e: Exception) {
                logger.error("Failed to capture PayPal order", e)
                payPalOutboxService.createPayPalCaptureEvent(token, "", reservationId, "FAILED")
                throw PayPalException("Failed to capture PayPal order: ${e.message}", e)
            }
        }

/*    @Transactional
    override fun setCompleted(token: String, paymentSystem:String){
        ( paymentRepository.findByPaypalOrderId(token) ?:  throw TokenNotFoundException("Token not found") ).apply {
            status = PaymentStatus.COMPLETED.value
            this.paymentSystem = paymentSystem
        }
    }*/
    @Transactional
    override fun setCompleted(token: String, paymentSystem: String) {
        val order = paymentRepository.findByPaypalOrderId(token)
            ?: throw TokenNotFoundException("Token not found")

        order.status = PaymentStatus.COMPLETED.value
        order.paymentSystem = paymentSystem

        paymentEventPublisher.publish(toEvent(order, PaymentStatus.COMPLETED.value))
    }

    @Transactional
    override fun setCancelled(token: String) {
        val order = paymentRepository.findByPaypalOrderId(token)
            ?: throw TokenNotFoundException("Token not found")

        order.status = PaymentStatus.CANCELLED.value

        paymentEventPublisher.publish(toEvent(order, PaymentStatus.COMPLETED.value))
    }

    @Transactional
    override fun setPaid(token: String) {
        val order = paymentRepository.findByPaypalOrderId(token)
            ?: throw TokenNotFoundException("Token not found")

        order.status = PaymentStatus.PAID.value

        paymentEventPublisher.publish(toEvent(order, PaymentStatus.COMPLETED.value))
    }

    override fun getOrderByPaypalId(id: String): PaymentOrderDTO? {
     return (paymentRepository.findByPaypalOrderId(id) ?: throw TokenNotFoundException("token not found")).toDTO()
    }

    override fun getPaymentSummary(reservationId: Long):PaymentSummaryDTO {
        return paymentRepository.findByReservationId(reservationId)?.toPaymentSummaryDTO() ?: throw TokenNotFoundException("Token not found")
    }

    /**
     * Get detailed information about a specific order
     */
    fun getOrderDetails(orderId: String): Order {
        try {
            val getOrderInput = GetOrderInput().apply {
                id = orderId
            }

            val response = payPalClient.ordersController.getOrder(getOrderInput) ?: throw ApiException("Failed to get PayPal order details")

            logger.info("Retrieved PayPal order details for: ${response.result.id}")
            return response.result
        }
        catch (e:ApiException){
            throw PaypalAPIException(e.message,e.responseCode)
        }
        catch (e: Exception) {
            logger.error("Failed to get PayPal order details", e)
            throw PayPalException("Failed to get PayPal order details: ${e.message}", e)
        }
    }

    private fun toEvent(order: PaymentOrder, newStatus: String) = PaymentStatusChanged(
        paymentId = order.id!!,
        reservationId = order.reservationId,
        status = newStatus,
        amount = order.amount,
        currency = order.currency.name,
        eventAt = System.currentTimeMillis()
    )

}