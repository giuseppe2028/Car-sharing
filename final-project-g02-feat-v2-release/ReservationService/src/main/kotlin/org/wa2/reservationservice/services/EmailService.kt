package org.wa2.reservationservice.services

import org.wa2.reservationservice.dtos.EmailDetails

interface EmailService {
    fun sendSimpleMail(details: EmailDetails): String
}