package org.wa2.reservationservice.entities

import jakarta.persistence.*
import java.util.*

@Entity
class VehicleNote (
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "vehicle_note_seq_gen")
    @Column(name = "id")
    @SequenceGenerator(name = "vehicle_note_seq_gen", sequenceName = "vehicle_note_seq", allocationSize = 1)
    var id: Long = 0L,
    @ManyToOne(fetch = FetchType.LAZY)
    var vehicle: Vehicle? = null,

    @Column(name="note_date",nullable = false)
    val noteDate: Date = Date(),

    @Column(nullable = false)
    val note: String = "",

    @Column(nullable = false)
    val author:String = ""
)