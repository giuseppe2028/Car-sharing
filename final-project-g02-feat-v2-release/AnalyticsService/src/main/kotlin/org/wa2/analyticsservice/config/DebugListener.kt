package org.wa2.analyticsservice.config

import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class DebugListener {
    @KafkaListener(topics = ["reservations.public.past_reservations"], groupId = "debug")
    fun readRaw(msg: String) {
        println("RAW MESSAGE da debug listener: $msg")
    }
}
