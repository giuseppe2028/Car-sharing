package org.wa2.reservationservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.wa2.reservationservice.entities.PastDefect

interface PastDefectRepository : JpaRepository<PastDefect, Long> {
    fun countByVehicle_Id(vehicleId: Long): Long
    fun findFirstByVehicle_IdOrderByDefectDateDesc(vehicleId: Long): PastDefect?
}