package org.wa2.reservationservice.networkData

data class PaymentResponse(
    val amount:Double,
    val paymentStatus:String,
    val billingAddress:String,
    val country:String,
    val zipCode:String,
    val paymentSystem:String,
)