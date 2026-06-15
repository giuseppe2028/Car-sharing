
package org.wa2.paymentservice.kafka

import com.fasterxml.jackson.databind.ObjectMapper
import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.CaptureStatus
import jakarta.transaction.Transactional
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import org.wa2.paymentservice.dtos.PaymentOrderDTO
import org.wa2.paymentservice.enums.PaymentStatus
import org.wa2.paymentservice.exceptions.PayPalException
import org.wa2.paymentservice.outbox.PayPalOutboxEvent
import org.wa2.paymentservice.outbox.PaypalOutboxService
import org.wa2.paymentservice.paypal.PayPalService
import org.wa2.paymentservice.repositories.PaymentRepository
import org.wa2.paymentservice.services.PaymentService
import org.wa2.paymentservice.utils.findPaymentSystem
import java.time.Duration

@Component
class PayPalOrderListener(
    private val payPalClient: PayPalService,
    private val objectMapper: ObjectMapper,
    private val paymentService: PaymentService,
    private val payPalOutboxService: PaypalOutboxService,

    ) {

    @KafkaListener(topics = ["paypal.public.paypal_outbox_events"], groupId = "\${spring.kafka.consumer.group-id:paypal-demo}")
    @Transactional
    fun processPayPalOrder(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {
        val logger = LoggerFactory.getLogger("PayPalOrderListener")
        try {
            logger.info("Received message: $message")
            if (message.isEmpty()) {
                ack.acknowledge()
                return;
            }
            // Parse the message from Kafka using the schema
            val eventData = objectMapper.readValue(message, PayPalOutboxEvent::class.java)

            val paypalToken = eventData.paypalToken
            val payerId = eventData.payerId

            val order = paymentService.getOrderByPaypalId(paypalToken) ?: throw PayPalException("PayPal order not found")
            
            if(eventData.status != "FAILED" ){
                handleValidOrder(order, ack, paypalToken, payerId, logger)
            }
            else{
                handleFailedOrder(paypalToken, payerId, order)
            }

        } catch (e: Exception) {
            ack.nack(Duration.ofSeconds(5))
            // Log the error and don't acknowledge the message, so it will be retried
            println("Error processing PayPal order: ${e.message}")
        }
    }

    private fun handleValidOrder(
        order: PaymentOrderDTO,
        ack: Acknowledgment,
        paypalToken: String,
        payerId: String,
        logger: Logger
    ) {
        when (order.status) {

            PaymentStatus.COMPLETED.value -> {
                //already processed, ack the message
                ack.acknowledge()
            }

            PaymentStatus.PAID.value -> {

                val response = payPalClient.captureOrder(paypalToken, payerId)

                when (response.purchaseUnits[0].payments.captures[0].status) {
                    CaptureStatus.COMPLETED -> {
                        paymentService.setCompleted(
                            paypalToken,
                            findPaymentSystem(response.paymentSource)
                        )
                        payPalOutboxService.createPayPalCaptureEvent(
                            paypalToken,
                            payerId,
                            order.reservationId,
                            "COMPLETED"
                        )

                    }

                    else -> {
                        handleFailedOrder(paypalToken, payerId, order)
                    }
                }
                logger.info("details: ${response.purchaseUnits[0].payments.captures[0].statusDetails}")
                ack.acknowledge()
            }

            else -> {
                println("Ignoring PayPal order event with status")
                ack.acknowledge()
            }
        }
    }

    private fun handleFailedOrder(
        paypalToken: String,
        payerId: String,
        order: PaymentOrderDTO
    ) {
        paymentService.setCancelled(paypalToken)
        payPalOutboxService.createPayPalCaptureEvent(paypalToken, payerId, order.reservationId, "DELETED")
    }
}
