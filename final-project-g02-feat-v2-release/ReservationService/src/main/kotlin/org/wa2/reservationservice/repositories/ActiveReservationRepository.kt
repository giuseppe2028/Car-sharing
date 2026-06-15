package org.wa2.reservationservice.repositories

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface ActiveReservationRepository:JpaRepository<ActiveReservationModel,Long>,
    JpaSpecificationExecutor<ActiveReservationModel> {
    @Query("""
    SELECT count(r) > 0 FROM ActiveReservationModel r
    WHERE r.vehicle.id = :vehicleId AND r.id <> :reservationId
    AND NOT (:newEnd <= r.startDate OR :newStart >= r.scheduledEndDate)
""")
    fun findOverlappingReservations(
        @Param("vehicleId") vehicleId: Long,
        @Param("newStart") newStart: LocalDate,
        @Param("newEnd") newEnd: LocalDate,
        @Param("reservationId") reservationId: Long
    ): Boolean

    @Query("""
        SELECT ar FROM ActiveReservationModel ar 
        WHERE ar.vehicle.id = :vehicleId 
        AND ar.startDate < :nextAvailableDate 
        AND ar.id != :excludeReservationId
        AND ar.status IN ('COMPLETED')
        ORDER BY ar.startDate ASC
    """)
    fun findReservationsAffectedByDelayedAvailability(
        @Param("vehicleId") vehicleId: Long,
        @Param("nextAvailableDate") nextAvailableDate: LocalDate,
        @Param("excludeReservationId") excludeReservationId: Long
    ): List<ActiveReservationModel>

    fun findActiveReservationModelById(reservationId: Long): ActiveReservationModel?
    fun findAllByUserId(userId: Long, pageable: Pageable): Page<ActiveReservationModel>
    fun findActiveReservationModelByUserIdAndId(userId: Long, reservationId: Long): ActiveReservationModel?
    fun deleteActiveReservationModelById(id: Long)
    fun findByIdAndUserId(reservationId: Long, userId: Long): ActiveReservationModel?
    fun findAllByVehicleId(vehicleId: Long): ActiveReservationModel?
    fun existsByVehicleId(vehicleId: Long): Boolean
    fun findAllByStatus(status: ReservationStatus): List<ActiveReservationModel>
    fun countByVehicle_Id(vehicleId: Long): Long
    fun findAllByVehicleIdAndStatusIn(vehicleId: Long, status: List<ReservationStatus>): List<ActiveReservationModel>
    fun existsByVehicleIdAndStartDateLessThanEqualAndScheduledEndDateGreaterThanEqualAndStatusIn(
        vehicleId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
        statuses: List<ReservationStatus>
    ): Boolean
}