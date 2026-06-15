package org.wa2.reservationservice.entities

import jakarta.persistence.*
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.util.*


@Entity
@Table(name = "past_reservations")
//@SequenceGenerator(name = "past_reservations_seq_gen", sequenceName = "past_reservations_seq", allocationSize = 1)
class PastReservationModel(

    @Id
    @Column(name = "id", nullable = false)
    var id: Long,

    @Column(name = "start_date", nullable = false)
    var startDate: LocalDate = LocalDate.now(),

    @Column(name = "scheduled_end_date", nullable = false)
    var scheduledEndDate: LocalDate = LocalDate.now(),

    @Column(name = "delivered_date", nullable = false)
    var deliveredDate: Date = Date(),

    @Column(name = "pickup_address", nullable = false)
    var pickupAddress:String = "",

    @Column(name = "dropoff_address", nullable = false)
    var pickoffAddress:String = "",

    @Column(name = "user_id", nullable = false)
    var userId:Long = 0L,

    @JoinColumn(name = "vehicle_id", nullable = false)
    @ManyToOne
    var vehicle:Vehicle,

    @Column(name = "vehicle_evaluation")
    var vehicleEvaluation:Int = 0,

    @Column(name = "kilometers_driven")
    val kilometersDriven: Double? = null,

    @Column(name = "final_kilometers")
    val finalKilometers: Double? = null,

    @Column(name = "cleanliness_score")
    val cleanlinessScore: Int? = null,

    @Column(name = "cleanliness_notes")
    val cleanlinessNotes: String? = null,

    @Column(name = "damage_assessment")
    val damageAssessment: String? = null,

    @Column(name = "has_damage")
    val hasDamage: Boolean = false,

    @Column(name = "staff_notes")
    val staffNotes: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_status", nullable = false)
    var status: ReservationStatus = ReservationStatus.PENDING,

    @Column(name = "evaluation_description")
    var evaluationDescription:String = "",

    ):BaseEntity()