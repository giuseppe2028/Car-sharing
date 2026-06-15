package org.wa2.reservationservice.entities

import jakarta.persistence.*
import org.wa2.reservationservice.enums.Status
import java.util.*

@Entity
@Table(name = "Maintenance")
class MaintenanceRecord (
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "maintenance_seq_gen")
    @Column(name = "id")
    @SequenceGenerator(name = "maintenance_seq_gen", sequenceName = "maintenance_seq", allocationSize = 1)
    var id: Long = 0L,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    var vehicle: Vehicle? = null,

    @Column(name="request_date", nullable = false)
    var requestMaintenanceDate: Date = Date(),

    @Column(name="end_date", nullable = false)
    var endMaintenanceDate: Date,

    @Column(name="scheduled_maintenance_date", nullable = false)
    var scheduledMaintenanceDate: Date = Date(),

    @Column(nullable = false)
    var description: String
)