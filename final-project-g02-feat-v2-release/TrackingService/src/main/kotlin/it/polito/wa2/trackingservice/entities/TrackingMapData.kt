package it.polito.wa2.trackingservice.entities

import jakarta.persistence.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "tracking_map_data")
class TrackingMapData (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    val month: Int,

    @Column(nullable = false)
    val year: Int,

    @Column(nullable = false)
    val idArea:Long,

    @Column(nullable = false)
    val count:Long
    )
