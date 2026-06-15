package org.wa2.reservationservice.entities

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

@Entity
@Table(name="active_reservations")
@SequenceGenerator(name = "active_reservations_seq_gen", sequenceName = "active_reservations_seq", allocationSize = 1)
class ActiveReservationModel(

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "active_reservations_seq_gen")
    @Column(name = "id")
    var id: Long = 0L,

    @Column(name = "start_date", nullable = false)
    var startDate:LocalDate = LocalDate.now(),

    @Column(name = "scheduled_end_date", nullable = false)
    var scheduledEndDate: LocalDate = LocalDate.now(),

    @Column(name = "release_date")
    var releaseDate:Date? = null,

    @Column(name = "pickup_address", nullable = false)
    var pickupAddress:String = "",

    @Column(name = "pickoff_address")
    var pickoffAddress:String = "",

    @Column(name = "user_id", nullable = false)
    var userId:Long = 0L,

    @JoinColumn(name = "vehicle_id", nullable = true)
    @ManyToOne
    var vehicle:Vehicle,

    @JoinColumn(name = "requested_car_model_id", nullable = false)
    @ManyToOne
    var requestedCarModel: CarModel,

    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_status", nullable = false)
    var status:ReservationStatus = ReservationStatus.PENDING,

    @Column(name = "warning_sent")
    var warningSent: Boolean = false,

    @Column(name = "pre_pickup_reminder_sent")
    var prePickupReminderSent: Boolean = false,

    @Column(name = "pickup_time", nullable = false)
    var pickupTime: LocalTime,

    @Column(name = "reassignment_required")
    var reassignmentRequired: Boolean = false,


):BaseEntity()
