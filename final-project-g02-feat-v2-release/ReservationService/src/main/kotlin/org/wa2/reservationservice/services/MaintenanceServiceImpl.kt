package org.wa2.reservationservice.services

import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.enums.MaintenanceSortField
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.repositories.MaintenanceRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.utils.MaintenanceSpecification
import java.util.*
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.dtos.MaintenanceEvent
import org.wa2.reservationservice.utils.MaintenanceUtils
import kotlin.math.min


@Service
@Validated
class MaintenanceServiceImpl(
    private val maintenanceRepository: MaintenanceRepository,
    private val vehicleRepository: VehicleRepository,
    private val genericEventPublisher: GenericEventPublisher
) : MaintenanceService {

    private val logger = LoggerFactory.getLogger(CarModelServiceImpl::class.java)

    override fun getAllMaintenancesFromVehicle(
        limit:Int,
        page:Int,
        vehicleId: Long,
        scheduledMaintenanceDate: Date?,
        status: Status?,
        startingDate:Date?,
        endingDate:Date?,
        sort: MaintenanceSortField?,
        order: String?,
    ): Page<MaintenanceRecordDTO> {

        if(page < 0 || limit < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")

        val sortPageable = if (sort == null) {
            Sort.unsorted()
        } else {
            when (order?.lowercase()) {
                "asc" -> Sort.by(Sort.Direction.ASC, sort.field)
                "desc" -> Sort.by(Sort.Direction.DESC, sort.field)
                else -> throw SortNotValidException("order must be 'asc' or 'desc' when sort is provided")
            }
        }
        val pageable = PageRequest.of(page, limit,sortPageable)
        val vehicle = vehicleRepository.findVehicleById(vehicleId) ?: throw VehicleNotFoundException("Vehicle not found")

        var spec: Specification<MaintenanceRecord> = MaintenanceSpecification.hasVehicle(vehicle)

        if(startingDate != null || endingDate != null) {
            spec = spec.and(MaintenanceSpecification.dataRange(startingDate,endingDate))
        }

        if (scheduledMaintenanceDate != null) {
            spec = spec.and(MaintenanceSpecification.scheduledMaintenanceDate(scheduledMaintenanceDate))
        }
        val all = maintenanceRepository.findAll(spec)

        val allFiltered = if (status != null) {
            all.filter { MaintenanceUtils.calculateStatus(it) == status }
        } else {
            all
        }
        val total = allFiltered.size.toLong()
        val start = (pageable.offset).toInt()
        val end = min(start + pageable.pageSize, allFiltered.size)

        val pageContent = if (start >= allFiltered.size) emptyList()
        else allFiltered.subList(start, end).map { it.toDTO() }

        return PageImpl(pageContent, pageable, total)
    }

    override fun insertMaintenanceRecord(
        maintenanceRecord: MaintenanceRecordDTO,
        vehicleId: Long
    ): MaintenanceRecordDTO {
        if(maintenanceRecord.endMaintenanceDate != null){
            if(maintenanceRecord.scheduledMaintenanceDate.before(maintenanceRecord.requestMaintenanceDate) || maintenanceRecord.endMaintenanceDate!!.before(maintenanceRecord.scheduledMaintenanceDate)) throw ErrorDateException("Error in date, scheduled date is before request date or end date is before scheduled date")
        }
        val vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow { VehicleNotFoundException("Vehicle with ID $vehicleId not found") }

        val entity = maintenanceRecord.copy(id = 0L).toEntity().apply {
            this.vehicle = vehicle
        }

        val saved = maintenanceRepository.save(entity)
        val result = saved.toDTO()

        logger.info("Inserted new maintenance record with values: $result")
        val eventType = when (result.status.name.uppercase()) {
            "PENDING"   -> "MaintenanceUpserted"
            "COMPLETED" -> "MaintenanceCompleted"
            else        -> "MaintenanceUpserted"
        }
        val event = MaintenanceEvent(
            id = result.id,
            event = eventType,
            vehicle_id = vehicleId.toString(),
            request_date = result.requestMaintenanceDate.time,
            end_date = result.endMaintenanceDate?.time ?: 0,
            description = result.description,
            status  = result.status.name,
            scheduled_maintenance_date = result.scheduledMaintenanceDate.toString()
            )
        genericEventPublisher.publish(event);

        return result
    }

    override fun getMaintenanceFromVehicleById(vehicleId: Long, maintenanceId: Long): MaintenanceRecordDTO {
        val result = maintenanceRepository.findMaintenanceRecordByVehicleId(vehicleId, maintenanceId)?.toDTO() ?: throw MaintenanceRecordNotFoundException("Maintenance with ID $maintenanceId not found")
        return result
    }

    override fun modifyMaintenanceRecord(
        vehicleId: Long,
        maintenanceRecordId: Long,
        maintenanceRecordDTO: MaintenanceRecordDTO
    ): MaintenanceRecordDTO {

        if(maintenanceRecordId != maintenanceRecordDTO.id) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "ID mismatch between path and body")

        if(maintenanceRecordDTO.scheduledMaintenanceDate.before(maintenanceRecordDTO.requestMaintenanceDate) || maintenanceRecordDTO.endMaintenanceDate!!.before(maintenanceRecordDTO.scheduledMaintenanceDate)) throw ErrorDateException("Error in date, scheduled date is before request date or end date is before scheduled date")

        val vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow { VehicleNotFoundException("Vehicle with ID $vehicleId not found") }

        val existingRecord = maintenanceRepository.findById(maintenanceRecordId)
            .orElseThrow { MaintenanceRecordNotFoundException("Maintenance record with ID $maintenanceRecordId not found") }

        if (existingRecord.vehicle?.id != vehicle.id) {
            throw MismatchBetweenVehicleIdAndMaintenanceRecordId("Maintenance record does not belong to vehicle with ID $vehicleId")
        }

        existingRecord.apply {
            requestMaintenanceDate = maintenanceRecordDTO.requestMaintenanceDate
            endMaintenanceDate = maintenanceRecordDTO.endMaintenanceDate
            scheduledMaintenanceDate = maintenanceRecordDTO.scheduledMaintenanceDate
            description = maintenanceRecordDTO.description
        }

        val saved = maintenanceRepository.save(existingRecord)

        logger.info("Modify the maintenance record: $saved")

        val event = MaintenanceEvent(
            id = saved.id,
            event = "MaintenanceUpdated",
            vehicle_id = vehicleId.toString(),
            request_date = saved.requestMaintenanceDate.time,
            end_date = saved.endMaintenanceDate.time,
            description = saved.description,
            status = MaintenanceUtils.calculateStatus(saved).name,
            scheduled_maintenance_date = saved.scheduledMaintenanceDate.toString()
        )
        genericEventPublisher.publish(event);

        return saved.toDTO()
    }

    @Transactional
    override fun deleteMaintenanceRecord(vehicleId: Long, maintenanceRecordId: Long) {
        if(!maintenanceRepository.existsMaintenanceRecordsByIdAndVehicleId(vehicleId = vehicleId, maintenanceId =  maintenanceRecordId)) throw MaintenanceRecordNotFoundException("Error: maintenance record with id $maintenanceRecordId or vehicle with id $vehicleId not found")
        maintenanceRepository.deleteByIdAndVehicleId(vehicleId = vehicleId, maintenanceId = maintenanceRecordId)

        val event = MaintenanceEvent(
            id = maintenanceRecordId,
            event = "MaintenanceDeleted",
            vehicle_id = vehicleId.toString(),
            request_date = null,
            end_date = null,
            description = null,
            status = null,
            scheduled_maintenance_date = null
        )
        genericEventPublisher.publish(event);

        logger.info("The maintenance record with id $maintenanceRecordId was deleted with result:")
    }

    override fun countByVehicleIdAndStatus(vehicleId: Long, status: Status): Long {
        val allRecords = maintenanceRepository.findByVehicle_Id(vehicleId)
        return allRecords.count { MaintenanceUtils.calculateStatus(it) == status }.toLong()
    }

    override fun findFirstByVehicleIdAndStatusOrderByScheduledMaintenanceDateAsc(
        vehicleId: Long,
        status: Status
    ): MaintenanceRecord? {
        val records = maintenanceRepository.findByVehicle_IdOrderByScheduledMaintenanceDateAsc(vehicleId)
        return records.firstOrNull { MaintenanceUtils.calculateStatus(it) == status }
    }

    override fun existsByVehicleIdAndStatusAndScheduledMaintenanceDateLessThanEqual(
        vehicleId: Long,
        status: Status,
        date: Date
    ): Boolean {
        val records = maintenanceRepository.findByVehicle_IdAndScheduledMaintenanceDateLessThanEqual(vehicleId, date)
        return records.any { MaintenanceUtils.calculateStatus(it) == status }
    }
}
