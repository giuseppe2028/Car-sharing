package org.wa2.reservationservice.services

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.lang.Nullable
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.dtos.MaintenanceRecordDTO
import org.wa2.reservationservice.dtos.VehicleDTO
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.enums.MaintenanceSortField
import org.wa2.reservationservice.enums.Status
import java.util.*

interface MaintenanceService {
    fun getAllMaintenancesFromVehicle(limit:Int, page:Int, vehicleId: Long, scheduledMaintenanceDate: Date?, status: Status?,startingDate: Date?, endingDate:Date?, sort:MaintenanceSortField?,order:String?): Page<MaintenanceRecordDTO>
    fun insertMaintenanceRecord(@Valid maintenanceRecord: MaintenanceRecordDTO, vehicleId: Long): MaintenanceRecordDTO
    fun getMaintenanceFromVehicleById(vehicleId: Long, maintenanceId: Long): MaintenanceRecordDTO
    fun modifyMaintenanceRecord(vehicleId: Long, maintenanceRecordId: Long,@Valid  maintenanceRecordDTO: MaintenanceRecordDTO): MaintenanceRecordDTO
    fun deleteMaintenanceRecord(vehicleId: Long, maintenanceRecordId: Long)
    fun countByVehicleIdAndStatus(vehicleId: Long, status: Status): Long
    fun findFirstByVehicleIdAndStatusOrderByScheduledMaintenanceDateAsc(
        vehicleId: Long,
        status: Status
    ): MaintenanceRecord?
    fun existsByVehicleIdAndStatusAndScheduledMaintenanceDateLessThanEqual(
        vehicleId: Long,
        status: Status,
        date: Date
    ): Boolean
}