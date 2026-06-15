package org.wa2.paymentservice.services

import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import org.wa2.paymentservice.events.PaymentStatusChanged

@Service
class PaymentEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, PaymentStatusChanged>
) {
    fun publish(evt: PaymentStatusChanged) {
        kafkaTemplate.send("payments.analytics.status_changed", evt.paymentId.toString(), evt)
    }
}
