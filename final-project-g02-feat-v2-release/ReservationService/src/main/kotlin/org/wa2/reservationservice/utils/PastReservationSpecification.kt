package org.wa2.reservationservice.utils

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.JoinType
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import java.util.*

object PastReservationSpecification {

    fun dataRange(startDate: Date?, scheduledEndDate: Date?): Specification<PastReservationModel?> {
        return Specification { root, _, cb ->
            when {
                // Entrambe le date presenti: filtra le reservations che si sovrappongono al range
                startDate != null && scheduledEndDate != null -> {
                    cb.and(
                        // La reservation deve iniziare prima o durante la fine del range
                        cb.lessThanOrEqualTo(root.get("startDate"), scheduledEndDate),
                        // La reservation deve finire durante o dopo l'inizio del range
                        cb.greaterThanOrEqualTo(root.get("scheduledEndDate"), startDate)
                    )
                }
                // Solo startDate: reservations che iniziano da questa data in poi
                startDate != null -> cb.greaterThanOrEqualTo(root.get("startDate"), startDate)
                // Solo scheduledEndDate: reservations che finiscono entro questa data
                scheduledEndDate != null -> cb.lessThanOrEqualTo(root.get("scheduledEndDate"), scheduledEndDate)
                // Nessun filtro
                else -> null
            }
        }
    }

    fun hasStartAddress(pickupAddress: String?): Specification<PastReservationModel?> {
        return Specification<PastReservationModel?> { root: Root<PastReservationModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("pickupAddress"), pickupAddress
            )
        }
    }

    fun hasEndAddress(pickoffAddress: String?): Specification<PastReservationModel?> {
        return Specification<PastReservationModel?> { root: Root<PastReservationModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("pickoffAddress"), pickoffAddress
            )
        }
    }

    fun hasModel(modelName: String): Specification<PastReservationModel?> {
        return Specification { root, _, cb ->
            val vehicleJoin = root.join<PastReservationModel?, Vehicle>("vehicle", JoinType.INNER)
            cb.equal(vehicleJoin.get<String>("model"), modelName)
        }
    }

    fun hasUser(userId: Long?): Specification<PastReservationModel?> {
        return Specification<PastReservationModel?> { root: Root<PastReservationModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("userId"), userId
            )
        }
    }
}