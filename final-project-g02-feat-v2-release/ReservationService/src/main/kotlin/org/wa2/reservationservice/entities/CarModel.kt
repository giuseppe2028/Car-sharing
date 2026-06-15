package org.wa2.reservationservice.entities

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import org.wa2.reservationservice.enums.DriveTrain
import org.wa2.reservationservice.enums.EngineType
import org.wa2.reservationservice.enums.Transmission
import java.time.LocalDateTime

@Entity
@Table(name = "car_model")
@SequenceGenerator(name = "car_model_seq_gen", sequenceName = "car_model_seq", allocationSize = 1)

class CarModel (
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "car_model_seq_gen")
    @Column(name = "id")
    var id: Long = 0L,

    @Column(nullable = false)
    var brand: String = "",

    @Column(nullable = false)
    var model: String = "",

    @Column(name = "model_year", nullable = false)
    val modelYear: Int,

    @Column(name = "segment", nullable = false)
    var segment: String? = null,

    @Column(name = "infotainment_options")
    @JdbcTypeCode(SqlTypes.ARRAY)
    var infotainmentOptions: List<String> = listOf(),

    @OneToMany(mappedBy = "carModel", cascade = [CascadeType.ALL])
    val vehicles: MutableSet<Vehicle> = mutableSetOf(),

    @Column(name = "safety_features")
    @JdbcTypeCode(SqlTypes.ARRAY)
    var safetyFeatures: List<String> = listOf(),


    @Column(nullable = false)
    var doors: Int,

    @Column(name = "seating_capacity", nullable = false)
    var seats: Int,

    @Column(name = "luggage_capacity")
    var luggageCapacity: Int = 0,

    @Column(nullable = false)
    var category: String,

    @Column(name = "engine_type", nullable = false)
    var engineType: String,

    @Column(nullable = false)
    var transmission: String,

    @Column(nullable = false)
    var drivetrain: String,

    @Column(nullable = false)
    var displacement:Double,

    @Column(name = "air_conditioning")
    var airConditioning: Boolean = false,

    @Column(name = "price_per_day", nullable = false)
    var dailyPrice: Double,

    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

){
/*    fun addInfotainmentOption(infotainmentOption: String) {
        infotainmentOptions.add(infotainmentOption)
        infotainmentOption.carModels.add(this)
    }*/
/*    fun addSafetyFeature(safetyFeature: SafetyFeature) {
        safetyFeatures.add(safetyFeature)
        safetyFeature.carModels.add(this)
    }*/
/*    fun addVehicle(vehicle: Vehicle) {
        vehicle.carModel = this
        vehicles.add(vehicle)
    }*/

}

