package org.wa2.analyticsservice.dtos

data class PaymentAnalyticsDTO(
    val totalCreated: Long = 0,
    val totalPaid: Long = 0,
    val totalCompleted: Long = 0,
    val totalCancelled: Long = 0,
    val gmvCompleted: Double = 0.0,
    val avgTicketCompleted: Double = 0.0
)