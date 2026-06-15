package org.wa2.paymentservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import org.wa2.paymentservice.dtos.PaymentOrderDTO
import org.wa2.paymentservice.entities.PaymentOrder

@Repository
interface PaymentRepository: JpaRepository<PaymentOrder, Long>, JpaSpecificationExecutor<PaymentOrder> {
    fun findByPaypalOrderId(paypalOrderId: String): PaymentOrder?
    fun findByReservationId(reservationId: Long): PaymentOrder?
}