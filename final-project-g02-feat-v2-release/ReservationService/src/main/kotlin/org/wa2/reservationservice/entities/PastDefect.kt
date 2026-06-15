package org.wa2.reservationservice.entities

import jakarta.persistence.*
import java.util.*

@Entity
class PastDefect(
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "past_defect_seq")
    @SequenceGenerator(name = "past_defect_seq", sequenceName = "past_defect_seq", allocationSize = 1)
    val id: Long = 0L,


    @ManyToOne(fetch = FetchType.LAZY)
    var vehicle: Vehicle? = null,

    @Column(name="defect_date")
    val defectDate: Date = Date(),

    @Column(nullable = false)
    val description: String,

    )