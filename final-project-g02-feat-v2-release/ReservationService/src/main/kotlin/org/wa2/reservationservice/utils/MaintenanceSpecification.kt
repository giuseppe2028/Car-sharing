package org.wa2.reservationservice.utils

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import org.wa2.reservationservice.enums.Status
import java.util.*

object MaintenanceSpecification {
    fun scheduledMaintenanceDate(date: Date?): Specification<MaintenanceRecord> {
        return Specification { root: Root<MaintenanceRecord>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            if (date != null) {
                criteriaBuilder.greaterThanOrEqualTo(root.get("scheduledMaintenanceDate"), date)
            } else {
                criteriaBuilder.conjunction()
            }
        }
    }

    fun hasVehicle(vehicle: Vehicle?): Specification<MaintenanceRecord> {
        return Specification { root: Root<MaintenanceRecord>, _, criteriaBuilder ->
            if (vehicle != null) {
                criteriaBuilder.equal(root.get<Vehicle>("vehicle"), vehicle)
            } else {
                criteriaBuilder.conjunction()
            }
        }
    }
    fun dataRange(startingDate: Date?, endingDate: Date?): Specification<MaintenanceRecord?> {
        return Specification { root, _, cb ->
            when {
                startingDate != null && endingDate != null ->
                    cb.between(root.get("scheduledMaintenanceDate"), startingDate, endingDate)
                startingDate != null ->
                    cb.greaterThanOrEqualTo(root.get("scheduledMaintenanceDate"), startingDate)
                endingDate != null ->
                    cb.lessThanOrEqualTo(root.get("scheduledMaintenanceDate"), endingDate)
                else -> null
            }
        }
    }
}