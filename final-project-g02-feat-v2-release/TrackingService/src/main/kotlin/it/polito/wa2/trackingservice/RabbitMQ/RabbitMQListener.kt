package it.polito.wa2.trackingservice.RabbitMQ

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import it.polito.wa2.trackingservice.dtos.TrackingDataDTO
import it.polito.wa2.trackingservice.service.TrackingService
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.integration.annotation.ServiceActivator
import org.springframework.messaging.Message
import org.springframework.stereotype.Component

@Component
class MqttListener(
    private val trackingService: TrackingService
) {

    @ServiceActivator(inputChannel = "mqttInputChannel")
    fun receiveMessage(message: Message<String>) {
        println(message.payload)
        val trackingData = parseMessage(message.payload)
        trackingService.insertTrackingData(trackingData)
    }

    private fun parseMessage(payload: String): TrackingDataDTO {
        return jacksonObjectMapper().readValue(payload, TrackingDataDTO::class.java)
    }
}

