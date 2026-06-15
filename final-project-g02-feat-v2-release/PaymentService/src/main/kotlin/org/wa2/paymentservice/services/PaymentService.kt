package org.wa2.paymentservice.services

import com.paypal.sdk.models.Order
import jakarta.validation.Valid
import org.springframework.validation.annotation.Validated
import org.wa2.paymentservice.dtos.PaymentOrderCreateDTO
import org.wa2.paymentservice.dtos.PaymentOrderDTO
import org.wa2.paymentservice.dtos.PaymentSummaryDTO

interface PaymentService {
    fun createOrder(@Valid paymentOrderCreateDTO: PaymentOrderCreateDTO): Order
    fun captureOrder(token:String): Order
    fun setCompleted(token:String,paymentSystem:String)
    fun setCancelled(token:String)
    fun setPaid(token:String)
    fun getOrderByPaypalId(id: String): PaymentOrderDTO?
    fun getPaymentSummary(reservationId:Long):PaymentSummaryDTO
}