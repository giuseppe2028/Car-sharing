package org.wa2.reservationservice.services

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.wa2.reservationservice.dtos.AnalyticsDTOs.AnalyticsDTO
import org.wa2.reservationservice.dtos.AnalyticsDTOs.VehicleAnalyticsDTO
import org.wa2.reservationservice.dtos.ReassignVehicleResponse
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.utils.ReservationSortField
import java.time.LocalDate
import java.util.*

interface ReservationService {
    fun getCurrentReservations(
        userId:Long,
        limit:Int,
        page:Int,
    ): Page<GetCurrentReservationsDTO>

    fun getSpecificReservation(
        userId:Long,
        reservationId:Long,
    ):GetCurrentReservationDTO

    fun getActiveReservation(
        reservationId: Long
    ): GetCurrentReservationDTO?

    fun deleteCurrentReservation(userId: Long,reservationId:Long)

    fun deletePastReservation(userId: Long, reservationId:Long)

    fun patchCurrentSpecificReservation(
        userId:Long,
        reservationId:Long,
        reservation: ModifyCurrentReservationDTO,
    ):CheckoutResponseDTO

    fun getPastReservation(reservationId:Long,userId: Long): GetPastReservationDTO

    fun getPastReservations(userId: Long, limit:Int, page: Int, startDate: Date?,scheduledEndDate:Date?,pickupAddress:String?,pickoffAddress:String?, sort: ReservationSortField?, order:String?):Page<GetPastReservationsDTO>

    fun getPastReservationsAdmin(limit:Int,page: Int,username:String?,model:String?,startDate: Date?,scheduledEndDate:Date?,pickupAddress:String?,pickoffAddress:String?, sort: ReservationSortField?, order:String?):Page<GetPastReservationsDTO>

    fun getCurrentReservationsAdmin(limit:Int,page: Int,username:String?,model:String?,startDate: Date?,scheduledEndDate:Date?,pickupAddress:String?,pickoffAddress:String?, sort: ReservationSortField?, order:String?):Page<GetCurrentReservationsDTO>

    fun putCurrentReservation(userId:Long,reservationId:Long,reservationDTO:GetCurrentReservationDTO):GetCurrentReservationDTO

    fun setCancelled(reservationId:Long)

    fun setCompleted(reservationId:Long)

    fun getSummaryPastReservation(reservationId:Long):SummaryPastReservationDTO

    fun getSummaryActiveReservation(reservationId: Long):SummaryActiveReservationDTO

    fun moveFromCurrentToPast()

    fun deleteCurrentReservationByStaff(userId: Long, reservationId: Long, reason: String)

    fun reassignVehicle(userId: Long, reservationId: Long, newVehicleId: Long): ReassignVehicleResponse

    fun confirmPickup(userId: Long, reservationId: Long)

    fun getAnalytics(): AnalyticsDTO

    fun getVehicleAnalytics(vehicleId: Long): VehicleAnalyticsDTO

}