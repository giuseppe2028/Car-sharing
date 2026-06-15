package org.wa2.reservationservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.wa2.reservationservice.entities.Vehicle
import java.time.LocalDate

@Repository
interface VehicleRepository:JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle>  {
    fun findVehicleById(id:Long): Vehicle?
    fun existsByLicensePlate(licensePlate:String): Boolean
    fun deleteVehicleById(id:Long)
    fun existsByVin(vin: String): Boolean
    fun existsVehicleById(id:Long):Boolean
    fun id(id: Long): MutableList<Vehicle>
    @Query("""
    SELECT v FROM Vehicle v 
    WHERE v.carModel.id = :carModelId
    AND NOT EXISTS (
        SELECT m FROM MaintenanceRecord m
        WHERE m.vehicle.id = v.id
        AND (m.scheduledMaintenanceDate <= :endDate AND m.endMaintenanceDate >= :startDate)
    )
    AND v.id NOT IN (
        SELECT r.vehicle.id FROM ActiveReservationModel r
        WHERE r.vehicle.carModel.id = :carModelId
        AND (r.startDate <= :endDate AND r.scheduledEndDate >= :startDate)
    )
""")
    fun findAvailableVehiclesByCarModelAndDateRange(
        @Param("carModelId") carModelId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<Vehicle>

    @Query("SELECT AVG(v.kilometersTravelled) FROM Vehicle v")
    fun findAverageKilometers(): Double
}