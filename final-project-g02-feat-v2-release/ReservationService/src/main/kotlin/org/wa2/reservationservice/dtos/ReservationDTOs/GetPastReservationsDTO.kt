package org.wa2.reservationservice.dtos.ReservationDTOs

import org.springframework.format.annotation.DateTimeFormat
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class GetPastReservationsDTO(
    var reservationId:Long,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val startDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val scheduledEndDate: LocalDate,
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val deliveredDate: Date,
    val pickupAddress:String,
    val pickoffAddress:String,
    val userId:Long,
    val licensePlate:String?,
    val vehicleEvaluation:Int,
    val status: ReservationStatus,
    val evaluationDescription:String,
    val kilometersDriven: Double?,
    val finalKilometers: Double?,
    val cleanlinessScore: Int?,
    val cleanlinessNotes: String?,
    val damageAssessment: String?,
    val hasDamage: Boolean,
    val staffNotes: String?
)

fun PastReservationModel.toGetPastReservationsDTO() = GetPastReservationsDTO(
    startDate = this.startDate,
    scheduledEndDate = this.scheduledEndDate,
    status = this.status,
    vehicleEvaluation = this.vehicleEvaluation,
    deliveredDate = this.deliveredDate,
    pickupAddress = this.pickupAddress,
    pickoffAddress = this.pickoffAddress,
    userId = this.userId,
    licensePlate = this.vehicle?.licensePlate,
    evaluationDescription = this.evaluationDescription,
    reservationId = this.id,
    kilometersDriven = this.kilometersDriven,
    finalKilometers = this.finalKilometers,
    cleanlinessScore = this.cleanlinessScore,
    cleanlinessNotes = this.cleanlinessNotes,
    damageAssessment = this.damageAssessment,
    hasDamage = this.hasDamage,
    staffNotes = this.staffNotes
)