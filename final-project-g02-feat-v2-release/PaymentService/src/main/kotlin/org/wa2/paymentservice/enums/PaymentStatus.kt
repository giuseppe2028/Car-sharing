package org.wa2.paymentservice.enums


enum class PaymentStatus(val value: String) {
    COMPLETED("COMPLETED"),
    CREATED("CREATED"),
    CANCELLED("CANCELLED"),
    PAID("PAID"),
}