package org.wa2.reservationservice.repositories

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Status
import java.time.LocalDate
import java.util.*

@Repository
    interface MaintenanceRepository: JpaRepository<MaintenanceRecord, Long>, JpaSpecificationExecutor<MaintenanceRecord> {
    @Query("SELECT m FROM MaintenanceRecord m WHERE m.vehicle.id = :vehicleId AND m.id = :maintenanceId")
    fun findMaintenanceRecordByVehicleId(vehicleId: Long, maintenanceId: Long): MaintenanceRecord?
    fun existsMaintenanceRecordsByIdAndVehicleId(maintenanceId: Long, vehicleId: Long): Boolean

    @Modifying
    @Query("DELETE FROM MaintenanceRecord m WHERE m.id = :maintenanceId AND m.vehicle.id = :vehicleId")
    fun deleteByIdAndVehicleId(vehicleId: Long, maintenanceId: Long)
    fun findByVehicle_Id(vehicleId: Long): List<MaintenanceRecord>
    fun findByVehicle_IdOrderByScheduledMaintenanceDateAsc(vehicleId: Long): List<MaintenanceRecord>
    fun findMaintenanceRecordByVehicle(
        vehicle: Vehicle,
        pageable: Pageable,
        spec: Specification<MaintenanceRecord>
    ): Page<MaintenanceRecord>
    fun findByVehicle_IdAndScheduledMaintenanceDateLessThanEqual(
        vehicleId: Long,
        date: Date
    ): List<MaintenanceRecord>

    @Query("""
        SELECT m 
        FROM MaintenanceRecord m 
        WHERE m.vehicle.id = :vehicleId
        AND m.scheduledMaintenanceDate > CURRENT_TIMESTAMP
        ORDER BY m.scheduledMaintenanceDate ASC
        LIMIT 1
    """)
    fun findNextActiveMaintenance(vehicleId: Long): MaintenanceRecord?
}