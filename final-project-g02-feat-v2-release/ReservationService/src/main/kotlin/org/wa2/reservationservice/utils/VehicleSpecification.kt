package org.wa2.reservationservice.utils

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import java.time.LocalDateTime
import java.time.LocalDate
import java.util.*

object VehicleSpecification {

    fun kilometers_travelled(kilometersTravelled: Double?): Specification<Vehicle?> {
        return Specification<Vehicle?> { root: Root<Vehicle?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            if (kilometersTravelled != null) {
                criteriaBuilder.lessThanOrEqualTo(
                    root.get<Double>("kilometersTravelled"),
                    kilometersTravelled
                )
            } else {
                criteriaBuilder.conjunction() // oppure 'null' se vuoi ignorare il filtro
            }
        }
    }

    fun minimumScore(minimumScore: Int): Specification<Vehicle?> {
        return Specification<Vehicle?> { root: Root<Vehicle?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.greaterThanOrEqualTo(
                root.get<Int>("minimumScore"),
                minimumScore
            )
        }
    }

    fun carModel(modelName: String): Specification<Vehicle?> {
        return Specification<Vehicle?> { root: Root<Vehicle?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("carModel").get<Any>("model"),
                modelName
            )
        }
    }

    fun maxMinimumScore(userReliabilityScore: Int): Specification<Vehicle?> {
        return Specification { root, _, criteriaBuilder ->
            criteriaBuilder.lessThanOrEqualTo(root.get<Int>("minimumScore"), userReliabilityScore)
        }
    }

    fun notVehicleId(vehicleId: Long): Specification<Vehicle?> {
        return Specification { root, _, criteriaBuilder ->
            criteriaBuilder.notEqual(root.get<Long>("id"), vehicleId)
        }
    }

    fun availablePeriod(availableFrom: String, availableUntil: String): Specification<Vehicle?> {
        return Specification<Vehicle?> { root: Root<Vehicle?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            val subquery = query!!.subquery(Long::class.java)
            val reservationRoot = subquery.from(ActiveReservationModel::class.java)

            val fromDateTime = if (availableFrom.contains("T")) {
                LocalDateTime.parse(availableFrom)
            } else {
                LocalDate.parse(availableFrom).atStartOfDay()
            }

            val untilDateTime = if (availableUntil.contains("T")) {
                LocalDateTime.parse(availableUntil)
            } else {
                LocalDate.parse(availableUntil).atTime(23, 59, 59)
            }

            subquery.select(reservationRoot.get<Long>("id"))
                .where(
                    criteriaBuilder.and(
                        criteriaBuilder.equal(reservationRoot.get<Any>("vehicle"), root),
                        criteriaBuilder.not(
                            criteriaBuilder.or(
                                criteriaBuilder.lessThan(
                                    reservationRoot.get("scheduledEndDate"),
                                    fromDateTime
                                ),
                                criteriaBuilder.greaterThan(
                                    reservationRoot.get("startDate"),
                                    untilDateTime
                                )
                            )
                        )
                    )
                )

            criteriaBuilder.not(criteriaBuilder.exists(subquery))
        }
    }
}