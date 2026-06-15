package org.wa2.reservationservice.services

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.wa2.reservationservice.dtos.AllVehicleDTO
import org.wa2.reservationservice.dtos.CreateVehicleDTO
import org.wa2.reservationservice.dtos.ModifyVehicleDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.CreateReservationDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.GetCurrentReservationDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.InsertedReservationResponseDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.VehicleDatesDTO
import org.wa2.reservationservice.dtos.VehicleDTO
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.enums.VehicleSortField
import java.time.LocalDate

interface VehicleService{
    fun getAllVehicles(limit:Int, page:Int, availability: Availability?, kilometersTravelled: Double?,sort:VehicleSortField?,order:String?,  minimumScore: Int?, carModel: String?, availableFrom: String?, availableUntil: String?): Page<AllVehicleDTO>
    fun getVehicle(id:Long):VehicleDTO
    fun insertVehicle(@Valid vehicle: CreateVehicleDTO):VehicleDTO
    fun modifyVehicle(@Valid vehicle: ModifyVehicleDTO,vehicleId: Long):VehicleDTO
    fun deleteVehicle(vehicleId: Long)
    fun insertReservation(@Valid reservation: CreateReservationDTO, carModelId: Long): InsertedReservationResponseDTO
    fun getDatesForVehicle(id:Long): VehicleDatesDTO
    fun getAllAvailableVehicles(reservationId: Long): MutableList<AllVehicleDTO>
    fun getUnavailableDates(vehicleId: Long): List<String> //TODO CREARE NUOVO DTO?
    fun getAvailableVehiclesByCarModel(
        carModelId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<AllVehicleDTO>
    fun getVehicleAvailabilityStatus(vehicleId: Long): Availability

}
