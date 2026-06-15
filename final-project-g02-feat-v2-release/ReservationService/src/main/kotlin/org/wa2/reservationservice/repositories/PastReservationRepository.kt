package org.wa2.reservationservice.repositories

import jakarta.validation.constraints.Past
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.enums.ReservationStatus
import java.util.*

interface PastReservationRepository:JpaRepository<PastReservationModel,Long>, JpaSpecificationExecutor<PastReservationModel> {
    fun findPastReservationByIdAndUserId(id: Long,userId: Long): PastReservationModel?
    fun deletePastReservationModelById(id:Long)
    fun countByStatus(status: ReservationStatus): Long
    fun countByVehicle_Id(vehicleId: Long): Long
    fun countByVehicle_IdAndStatus(vehicleId: Long, status: ReservationStatus): Long

    @Query("""
        SELECT pr.pickupAddress, COUNT(pr) 
        FROM PastReservationModel pr 
        GROUP BY pr.pickupAddress 
        ORDER BY COUNT(pr) DESC
    """)
    fun pickupFrequencies(): List<Array<Any>>

    @Query("""
        SELECT pr.pickoffAddress, COUNT(pr) 
        FROM PastReservationModel pr 
        GROUP BY pr.pickoffAddress 
        ORDER BY COUNT(pr) DESC
    """)
    fun dropoffFrequencies(): List<Array<Any>>

    @Query("""
        SELECT pr.pickupAddress, pr.pickoffAddress, COUNT(pr) 
        FROM PastReservationModel pr 
        GROUP BY pr.pickupAddress, pr.pickoffAddress 
        ORDER BY COUNT(pr) DESC
    """)
    fun routeFrequencies(): List<Array<Any>>

    @Query("""
        SELECT v.id, v.licensePlate, AVG(pr.vehicleEvaluation), COUNT(pr) 
        FROM PastReservationModel pr 
        JOIN pr.vehicle v 
        WHERE pr.vehicleEvaluation > 0 AND pr.status = org.wa2.reservationservice.enums.ReservationStatus.COMPLETED
        GROUP BY v.id, v.licensePlate
        ORDER BY AVG(pr.vehicleEvaluation) DESC
    """)
    fun bestRatedVehiclesRaw(): List<Array<Any>>

    @Query("""
        SELECT v.id, v.licensePlate, AVG(pr.vehicleEvaluation), COUNT(pr) 
        FROM PastReservationModel pr 
        JOIN pr.vehicle v 
        WHERE pr.vehicleEvaluation > 0 AND pr.status = org.wa2.reservationservice.enums.ReservationStatus.COMPLETED
        GROUP BY v.id, v.licensePlate
        ORDER BY AVG(pr.vehicleEvaluation) ASC
    """)
    fun worstRatedVehiclesRaw(): List<Array<Any>>

    @Query(
        """select avg(case when pr.vehicleEvaluation > 0 then pr.vehicleEvaluation else null end)
           from PastReservationModel pr
           where pr.vehicle.id = :vehicleId"""
    )
    fun averageEvaluation(@Param("vehicleId") vehicleId: Long): Double?

    @Query(
        """select pr from PastReservationModel pr
           where pr.vehicle.id = :vehicleId and pr.vehicleEvaluation > 0
           order by pr.deliveredDate desc"""
    )
    fun findRatedByVehicleOrderByDeliveredDesc(@Param("vehicleId") vehicleId: Long): List<PastReservationModel>

    // Attenzione: in entity il campo è "pickoffAddress" (non "dropoffAddress")
    @Query(
        """select pr.pickupAddress as pickup, pr.pickoffAddress as dropoff, count(pr) as cnt
           from PastReservationModel pr
           where pr.vehicle.id = :vehicleId
           group by pr.pickupAddress, pr.pickoffAddress
           order by cnt desc"""
    )
    fun topRoutes(@Param("vehicleId") vehicleId: Long): List<Array<Any>>

    @Query(
        """select max(pr.deliveredDate) from PastReservationModel pr
           where pr.vehicle.id = :vehicleId"""
    )
    fun lastDeliveredDate(@Param("vehicleId") vehicleId: Long): java.util.Date?

    fun findByVehicle_Id(vehicleId: Long): List<PastReservationModel>

    @Query("SELECT MAX(pr.deliveredDate) FROM PastReservationModel pr WHERE pr.vehicle.id = :vehicleId")
    fun findLastDeliveryDate(@Param("vehicleId") vehicleId: Long): Date?

    @Query("SELECT COUNT(pr) FROM PastReservationModel pr WHERE pr.vehicle.id = :vehicleId AND pr.deliveredDate >= :fromDate")
    fun countReservationsSince(@Param("vehicleId") vehicleId: Long, @Param("fromDate") fromDate: Date): Int
}