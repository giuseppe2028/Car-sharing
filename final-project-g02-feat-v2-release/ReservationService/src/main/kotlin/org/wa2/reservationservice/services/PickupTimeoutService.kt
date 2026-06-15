package org.wa2.reservationservice.services

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.wa2.reservationservice.dtos.EmailDetails
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.enums.ReservationStatus
import org.wa2.reservationservice.exceptions.UserNotFoundException
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.PastReservationRepository
import org.wa2.reservationservice.utils.Utils
import java.time.LocalDateTime
import java.util.Date

@Service
@Component
class PickupTimeoutService(
    private val reservationRepository: ActiveReservationRepository,
    private val pastReservationRepository: PastReservationRepository,
    private val emailService: EmailService,
    private val userServiceClient: UserServiceClientAdapter
) {

    private val logger = LoggerFactory.getLogger(PickupTimeoutService::class.java)

    // Scheduled task che viene eseguito ogni 5 minuti
    @Scheduled(fixedRate = 300000)
    @Transactional
    fun checkPickupTimeouts() {
        logger.info("Running pickup timeout check...")

        val now = LocalDateTime.now()

        // Trova tutte le prenotazioni attive con status COMPLETED (non ancora ritirate)
        val activeReservations = reservationRepository.findAllByStatus(ReservationStatus.COMPLETED)

        activeReservations.forEach { reservation ->
            // Combina data e orario di pickup per ottenere il momento esatto
            val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

            val minutesUntilPickup = java.time.Duration.between(now, pickupDateTime).toMinutes()
            val minutesAfterPickup = java.time.Duration.between(pickupDateTime, now).toMinutes()

            when {
                // Reminder 15 minuti PRIMA del pickup
                minutesUntilPickup in 1..15 && !reservation.prePickupReminderSent -> {
                    sendPrePickupReminderEmail(reservation)
                    reservation.prePickupReminderSent = true
                    reservationRepository.save(reservation)
                }

                // Warning 15 minuti DOPO l'orario di pickup (se non ha ancora ritirato)
                minutesAfterPickup >= 15 && !reservation.warningSent && pickupDateTime.isBefore(now) -> {
                    sendWarningEmail(reservation)
                    reservation.warningSent = true
                    reservationRepository.save(reservation)
                }

                // Auto-cancellazione dopo 60 minuti dall'orario di pickup
                minutesAfterPickup >= 60 && pickupDateTime.isBefore(now) -> {
                    autoCancelReservation(reservation, "Customer failed to pick up vehicle within 60 minutes of scheduled pickup time")
                }
            }
        }
    }

    private fun sendPrePickupReminderEmail(reservation: ActiveReservationModel) {
        try {
            val user = userServiceClient.getUserById(reservation.userId)
                ?: throw UserNotFoundException("User not found")

            val emailDetails = EmailDetails(
                recipient = user.mail,
                subject = "Pickup Reminder - Reservation #${reservation.id} Starting Soon", msgBody = Utils.buildPrePickupReminderEmailBody(reservation)
            )

            emailService.sendSimpleMail(emailDetails)
            logger.info("Pre-pickup reminder email sent to user ${reservation.userId} for reservation ${reservation.id}")
        } catch (e: Exception) {
            logger.error("Failed to send pre-pickup reminder email for reservation ${reservation.id}: ${e.message}")
        }
    }

    private fun sendWarningEmail(reservation: ActiveReservationModel) {
        try {
            val user = userServiceClient.getUserById(reservation.userId)
                ?: throw UserNotFoundException("User not found")

            val emailDetails = EmailDetails(
                recipient = user.mail,
                subject = "Pickup Warning - Reservation #${reservation.id} Overdue",
                msgBody = Utils.buildWarningEmailBody(reservation)
            )

            emailService.sendSimpleMail(emailDetails)
            logger.info("Warning email sent to user ${reservation.userId} for reservation ${reservation.id}")
        } catch (e: Exception) {
            logger.error("Failed to send warning email for reservation ${reservation.id}: ${e.message}")
        }
    }

    private fun autoCancelReservation(reservation: ActiveReservationModel, reason: String) {
        try {
            val user = userServiceClient.getUserById(reservation.userId)
                ?: throw UserNotFoundException("User not found")

            // Sposta la prenotazione in past con stato AUTO_CANCELED
            val pastReservation = PastReservationModel(
                id = reservation.id,
                startDate = reservation.startDate,
                scheduledEndDate = reservation.scheduledEndDate,
                deliveredDate = Date(),
                pickupAddress = reservation.pickupAddress,
                pickoffAddress = reservation.pickoffAddress,
                userId = reservation.userId,
                vehicle = reservation.vehicle,
                status = ReservationStatus.AUTO_CANCELED,
                evaluationDescription = reason
            )

            pastReservationRepository.save(pastReservation)
            reservationRepository.deleteById(reservation.id)

            // Invia email di cancellazione automatica
            val emailDetails = EmailDetails(
                recipient = user.mail,
                subject = "Reservation Auto-Cancelled - ID: ${reservation.id}",
                msgBody = Utils.buildAutoCancellationEmailBody(reservation, reason)
            )

            emailService.sendSimpleMail(emailDetails)

            logger.info("Reservation ${reservation.id} auto-cancelled for user ${reservation.userId}")

        } catch (e: Exception) {
            logger.error("Failed to auto-cancel reservation ${reservation.id}: ${e.message}")
            reservationRepository.save(reservation)
        }
    }
}