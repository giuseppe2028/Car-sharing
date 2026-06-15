package org.wa2.reservationservice.kafka

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import org.wa2.reservationservice.data.PayPalOutboxEventData
import org.wa2.reservationservice.enums.ReservationStatus
import org.wa2.reservationservice.exceptions.ReservationNotFoundException
import org.wa2.reservationservice.services.ReservationService
import org.wa2.reservationservice.services.ReservationServiceImpl
import java.time.Duration


@Component
class ReservationOrderListener(
    private val objectMapper: ObjectMapper,
    private val reservationService: ReservationService,
) {

    @KafkaListener(topics = ["paypal.public.paypal_outbox_events"], groupId = "\${spring.kafka.consumer.group-id:reservation-demo}")
    @Transactional
    fun processOrderListener(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {

        val logger = LoggerFactory.getLogger("ReservationOrderListener")
        try {
            logger.info("Received message from reservation service: $message")
            if (message.isEmpty()) {
                ack.acknowledge()
                return;
            }

            // Parse the message from Kafka using the schema
            val eventData = objectMapper.readValue(message, PayPalOutboxEventData::class.java)

            if(eventData.status == "CAPTURED") return //Filter the message

            val reservationId = eventData.reservationId

            val reservation = reservationService.getActiveReservation(reservationId) ?: throw ReservationNotFoundException("Reservation not found: $reservationId")

            when (reservation.reservationStatus) {
                ReservationStatus.PENDING -> {
                    if(eventData.status == "COMPLETED") {
                        logger.info("Updating reservation to status: ${ReservationStatus.COMPLETED}")
                        reservationService.setCompleted(reservationId)
                    }else if(eventData.status == "DELETED") {
                        logger.info("Updating reservation to status: cancelled")
                        reservationService.setCancelled(reservationId)
                    }
                    logger.info("sono in pending: $message")
                    ack.acknowledge()
                }
                ReservationStatus.COMPLETED -> {
                    //already processed, ack the message
                    ack.acknowledge()
                }
                ReservationStatus.DELETED -> {
                    //already processed, ack the message
                    ack.acknowledge()
                }

                ReservationStatus.CANCELED -> {
                    //already processed, ack the message
                    ack.acknowledge()
                }

                ReservationStatus.CONFIRMED -> {
                    //already processed, ack the message
                    ack.acknowledge()
                }
                ReservationStatus.AUTO_CANCELED -> { //NON E' PRESENTE RIMBORSO
                    //already processed, ack the message
                    ack.acknowledge()
                }
            }
        } catch (e: Exception) {
            ack.nack(Duration.ofSeconds(5))
            // Log the error and don't acknowledge the message, so it will be retried
            println("Error processing PayPal order: ${e.message}")
        }
    }
}