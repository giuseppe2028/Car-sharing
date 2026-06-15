package org.wa2.reservationservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote

@Repository
interface NoteRepository:JpaRepository<VehicleNote, Long>, JpaSpecificationExecutor<VehicleNote>  {
    fun findVehicleNoteByIdAndVehicleId(id: Long, vehicleId: Long):VehicleNote?
    fun existsVehicleNotesById(id:Long):Boolean
    fun deleteVehicleNoteById(id:Long)
}