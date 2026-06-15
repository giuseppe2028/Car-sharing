package org.wa2.reservationservice.entities

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "Vehicle")
class Vehicle (
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "vehicle_seq_gen")
    @Column(name = "id")
    @SequenceGenerator(name = "vehicle_seq_gen", sequenceName = "vehicle_seq", allocationSize = 1)
    var id: Long = 0L,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id")
    var carModel: CarModel,

    @OneToMany(mappedBy = "vehicle", cascade = [(CascadeType.ALL)] )
    val vehicleNotes: MutableSet<VehicleNote> = mutableSetOf(),

    @OneToMany(mappedBy = "vehicle", cascade = [(CascadeType.ALL)] )
    val pastDefects: MutableSet<PastDefect> = mutableSetOf(),

    @OneToMany(mappedBy = "vehicle", cascade = [(CascadeType.ALL)] )
    val maintenanceRecords: MutableSet<MaintenanceRecord> = mutableSetOf(),

    @Column(name = "license_plate", length = 20, unique = true, nullable = false)
    val licensePlate: String = "",

    @Column(length = 17,unique = true, nullable = false)
    val vin:String = "",

    @Column(name = "kilometers_travelled")
    var kilometersTravelled: Double = 0.0,

    @Column(name="pending_cleaning")
    var pendingCleaning: Boolean = false,

    @Column(name="pending_repairs")
    var pendingRepairs: Boolean = false,

    @OneToMany(mappedBy = "vehicle")
    val activeReservations: MutableSet<ActiveReservationModel> = mutableSetOf(),

    @Column(nullable = false, name = "minimum_score")
    val minimumScore:Int = 0

){

    fun addNote(note: VehicleNote) {
        note.vehicle = this
        vehicleNotes.add(note)
    }

    fun addActiveReservations(activeReservation: ActiveReservationModel){
        activeReservation.vehicle = this
        activeReservations.add(activeReservation)
    }

    fun addPastDefect(pastDefect: PastDefect) {
        pastDefect.vehicle = this
        pastDefects.add(pastDefect)
    }

    fun addMaintenanceRecord(maintenanceRecord: MaintenanceRecord) {
        maintenanceRecord.vehicle = this
        maintenanceRecords.add(maintenanceRecord)
    }

}