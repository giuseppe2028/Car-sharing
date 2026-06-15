package org.wa2.reservationservice.services


import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import org.wa2.reservationservice.dtos.EmailDetails

@Service
class EmailServiceImpl(
    private val javaMailSender: JavaMailSender
) : EmailService {

    @Value("\${spring.mail.username}")
    private lateinit var sender: String

    override fun sendSimpleMail(details: EmailDetails): String {
        return try {
            val mailMessage = SimpleMailMessage().apply {
                from = sender
                setTo(details.recipient)
                text = details.msgBody
                subject = details.subject
            }
            javaMailSender.send(mailMessage)
            "Mail sent successfully"
        } catch (e: Exception) {
            "Error while sending mail"
        }
    }
}
