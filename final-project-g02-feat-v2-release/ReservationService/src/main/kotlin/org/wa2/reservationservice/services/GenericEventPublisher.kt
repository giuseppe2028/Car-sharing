package org.wa2.reservationservice.services

import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import org.wa2.reservationservice.dtos.Event
import org.wa2.reservationservice.dtos.MaintenanceEvent
import org.wa2.reservationservice.dtos.ReservationEvent
import org.wa2.reservationservice.dtos.VehicleEvent

@Service
class GenericEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, Event>
) {

    fun publish(event: Event) {
        val topic = findEvent(event)
        kafkaTemplate.send(topic, event.aggKey, event)
    }

    private fun findEvent(event: Event):String{
        return when(event){
            is ReservationEvent ->"reservations.public.past_reservations"
            is MaintenanceEvent -> "reservations.public.maintenance"
            is VehicleEvent -> "reservations.public.vehicles"
            else -> throw IllegalArgumentException("Unknown event type: ${event::class.java}")
        }
    }
}