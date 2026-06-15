package org.wa2.reservationservice.utils

import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.Vehicle
import java.time.format.DateTimeFormatter

object Utils {

    fun calculateNewScore(prevScore:Int,totalRental:Long,newScore:Int): Int {
        return ((prevScore*totalRental + newScore)/(totalRental+1)).toInt()
    }

    fun calculateReliabilityImpact(
        baseScore: Int,
        cleanlinessScore: Int,
        hasDamage: Boolean,
        isLateReturn: Boolean
    ): Int {
        var adjustedScore = baseScore

        when {
            cleanlinessScore <= 3 -> adjustedScore -= 2
            cleanlinessScore <= 5 -> adjustedScore -= 1
            cleanlinessScore >= 8 -> adjustedScore += 1
        }

        if (hasDamage) {
            adjustedScore -= 3
        }

        if (isLateReturn) {
            adjustedScore -= 2
        }

        return adjustedScore.coerceIn(1, 10)
    }

    // Funzione di supporto per costruire il corpo dell'email di cancellazione
    fun buildCancellationEmailBody(reservation: ActiveReservationModel, reason: String): String {
        val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

        return """
        Dear Customer,

        We regret to inform you that your reservation has been cancelled by our staff.

        Cancelled reservation details:
        - Reservation ID: ${reservation.id}
        - Scheduled Pickup: ${pickupDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))}
        - Scheduled end date: ${reservation.scheduledEndDate}
        - Vehicle: ${reservation.vehicle.carModel?.brand} ${reservation.vehicle.carModel?.model} (${reservation.vehicle.licensePlate})
        - Pickup address: ${reservation.pickupAddress}
        - Drop-off address: ${reservation.pickoffAddress}

        Reason for cancellation: $reason

        We apologize for the inconvenience. If you have any questions, feel free to contact us.

        Best regards,  
        The Reservation Management Team
    """.trimIndent()
    }

    // Funzione di supporto per costruire il corpo dell'email di riassegnazione
    fun buildReassignmentEmailBody(reservation: ActiveReservationModel, oldVehicle: Vehicle, newVehicle: Vehicle): String {
        val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

        return """
        Dear Customer,

        We would like to inform you that the vehicle assigned to your reservation has been changed.

        Reservation details:
        - Reservation ID: ${reservation.id}
        - Scheduled Pickup: ${pickupDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))}
        - Scheduled end date: ${reservation.scheduledEndDate}
        - Pickup address: ${reservation.pickupAddress}
        - Drop-off address: ${reservation.pickoffAddress}

        Vehicle update:
        - Previous vehicle: ${oldVehicle.carModel?.brand} ${oldVehicle.carModel?.model} (${oldVehicle.licensePlate})
        - New vehicle:  ${oldVehicle.carModel?.brand} ${newVehicle.carModel?.model} (${newVehicle.licensePlate})

        All other terms of the reservation remain unchanged.

        For further information, feel free to contact us.

        Best regards,  
        The Reservation Management Team
    """.trimIndent()
    }

    fun buildPrePickupReminderEmailBody(reservation: ActiveReservationModel): String {
        val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

        return """
        Dear Customer,
        
        This is a friendly reminder that your car reservation #${reservation.id} is starting soon!
        
        Reservation Details:
        - Reservation ID: ${reservation.id}
        - Vehicle: ${reservation.vehicle.carModel?.brand} ${reservation.vehicle.carModel?.model} (${reservation.vehicle.licensePlate})
        - Scheduled Pickup: ${pickupDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))}
        - Pickup Location: ${reservation.pickupAddress}
        
        Please arrive at the pickup location on time. Our staff will be waiting to hand over your vehicle.
        
        Important: If you don't pick up your vehicle within 60 minutes from the start time, 
        your reservation will be automatically cancelled and the vehicle will be reassigned.
        
        If you need to reschedule or have any questions, please contact our support team immediately.
        
        Best regards,
        Car Rental Team
    """.trimIndent()
    }

    fun buildWarningEmailBody(reservation: ActiveReservationModel): String {
        val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

        return """
            Dear Customer,
            
            This is a reminder that your car reservation #${reservation.id} is waiting for pickup.
            
            Reservation Details:
            - Reservation ID: ${reservation.id}
            - Vehicle: ${reservation.vehicle.carModel?.brand} ${reservation.vehicle.carModel?.model} (${reservation.vehicle.licensePlate})
            - Scheduled Pickup: ${pickupDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))}
            - Pickup Location: ${reservation.pickupAddress}
            
            Please note that if you don't pick up your vehicle within 60 minutes from the start time, 
            your reservation will be automatically cancelled.
            
            If you need assistance, please contact our support team.
            
            Best regards,
            Car Rental Team
        """.trimIndent()
    }

    fun buildAutoCancellationEmailBody(reservation: ActiveReservationModel, reason: String): String {
        val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

        return """
            Dear Customer,
            
            We regret to inform you that your car reservation #${reservation.id} has been automatically cancelled.
            
            Reason: $reason
            
            Reservation Details:
            - Reservation ID: ${reservation.id}
            - Vehicle: ${reservation.vehicle.carModel?.brand} ${reservation.vehicle.carModel?.model} (${reservation.vehicle.licensePlate})
            - Scheduled Pickup: ${pickupDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))}
            - Pickup Location: ${reservation.pickupAddress}
            
            The vehicle has been made available for other customers.
            
            If this cancellation was made in error or if you have any questions, 
            please contact our support team immediately.
                        
            Best regards,
            Car Rental Team
        """.trimIndent()
    }

    fun Vehicle.toDisplayString(): String {
        return "$carModel. ($licensePlate)"
    }
}