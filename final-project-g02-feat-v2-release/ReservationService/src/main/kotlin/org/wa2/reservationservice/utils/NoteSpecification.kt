package org.wa2.reservationservice.utils

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import java.util.*

object NoteSpecification {

    fun hasVehicleId(vehicleId: Long): Specification<VehicleNote?> {
        return Specification { root, _, criteriaBuilder ->
            criteriaBuilder.equal(root.get<Vehicle>("vehicle").get<Long>("id"), vehicleId)
        }
    }

    fun hasAuthor(author: String?): Specification<VehicleNote?> {
        return Specification<VehicleNote?> { root: Root<VehicleNote?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("author"),
                author
            )
        }
    }

    fun dataRange(startingDate: Date?, endingDate: Date?): Specification<VehicleNote?> {
        return Specification { root, _, cb ->
            when {
                startingDate != null && endingDate != null ->
                    cb.between(root.get("noteDate"), startingDate, endingDate)
                startingDate != null ->
                    cb.greaterThanOrEqualTo(root.get("noteDate"), startingDate)
                endingDate != null ->
                    cb.lessThanOrEqualTo(root.get("noteDate"), endingDate)
                else -> null
            }
        }
    }

}