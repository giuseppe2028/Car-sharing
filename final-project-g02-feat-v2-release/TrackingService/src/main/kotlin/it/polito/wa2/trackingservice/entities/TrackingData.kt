package it.polito.wa2.trackingservice.entities

import jakarta.persistence.*
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime

@Entity
@Table(name = "tracking_data")
class TrackingData (

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    val carId: String,

    @Column(nullable = false)
    val trackingRegistrationTime: LocalDateTime,

    @Column(nullable = false)
    val longitude: Double,

    @Column(nullable = false)
    val latitude: Double,

    @Column(nullable = false)
    val speed: Double,

    @Column(nullable = false)
    val fuel:Double,

    @Column(nullable = false)
    val guideStyle:Int,


    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime? = null,

    )
