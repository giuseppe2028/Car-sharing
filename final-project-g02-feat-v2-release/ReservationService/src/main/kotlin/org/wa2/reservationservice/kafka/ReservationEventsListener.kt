package org.wa2.reservationservice.kafka

import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class ReservationEventsListener {
    @KafkaListener(topics = ["reservations.public.maintenance"], groupId = "analytics")
    fun consume(message: String) {
        println("Ricevuto evento: $message")
    }
}
