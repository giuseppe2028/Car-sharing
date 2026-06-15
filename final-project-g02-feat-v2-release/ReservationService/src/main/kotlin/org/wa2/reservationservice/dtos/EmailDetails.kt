package org.wa2.reservationservice.dtos

data class EmailDetails(
    val recipient: String,
    val msgBody: String,
    val subject: String,
)