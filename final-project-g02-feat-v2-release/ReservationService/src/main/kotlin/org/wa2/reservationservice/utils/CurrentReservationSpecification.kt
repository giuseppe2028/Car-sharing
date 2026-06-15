package org.wa2.reservationservice.utils

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import org.wa2.reservationservice.entities.*
import java.util.*

object CurrentReservationSpecification {

    fun dataRange(startDate: Date?, scheduledEndDate: Date?): Specification<ActiveReservationModel?> {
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

    fun hasStartAddress(startAddress: String?): Specification<ActiveReservationModel?> {
        return Specification<ActiveReservationModel?> { root: Root<ActiveReservationModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("pickupAddress"), startAddress
            )
        }
    }

    fun hasEndAddress(endAddress: String?): Specification<ActiveReservationModel?> {
        return Specification<ActiveReservationModel?> { root: Root<ActiveReservationModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("pickoffAddress"), endAddress
            )
        }
    }

    fun hasModel(model: String?): Specification<ActiveReservationModel?> {
        return Specification { root, _, cb ->
            if (model == null) {
                cb.conjunction() // always true
            } else {
                val vehicleJoin = root.join<ActiveReservationModel, Vehicle>("vehicle")
                val carModelJoin = vehicleJoin.join<Vehicle, CarModel>("carModel")
                cb.equal(carModelJoin.get<String>("model"), model)
            }
        }
    }

    fun hasUser(user: Long?): Specification<ActiveReservationModel?> {
        return Specification<ActiveReservationModel?> { root: Root<ActiveReservationModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("userId"), user
            )
        }
    }
}