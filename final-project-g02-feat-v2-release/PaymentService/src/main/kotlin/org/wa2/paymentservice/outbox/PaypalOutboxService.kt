package org.wa2.paymentservice.outbox

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

@Service
class PaypalOutboxService(
    private val paypalOutboxRepository: PayPalOutboxRepository
) {

    @Transactional
    fun createPayPalCaptureEvent(paypalToken: String, payerId: String, reservationId: Long, status: String) {
        val event = PayPalOutboxEvent(
            paypalToken = paypalToken,
            payerId = payerId,
            reservationId = reservationId,
            status = status,
        )
        val cdcOptimization = paypalOutboxRepository.save(event)
        paypalOutboxRepository.delete(cdcOptimization)
    }


}