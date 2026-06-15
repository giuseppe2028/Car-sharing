package org.wa2.reservationservice.utils

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.entities.*
import java.time.LocalDate
import java.util.*


object CarModelSpecification {
    fun hasBrand(brand: String?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("brand"),
                brand
            )
        }
    }

    fun hasModel(model: String?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("model"),
                model
            )
        }
    }
    fun hasYear(modelYear: Int?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("modelYear"),
                modelYear
            )
        }
    }

    fun hasEngineType(engineType: String?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("engineType"),
                engineType
            )
        }
    }

    fun hasSegment(segment: String?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("segment"),
                segment
            )
        }
    }

    fun hasSeatingCapacity(seatingCapacity: Int?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("seats"),
                seatingCapacity
            )
        }
    }

    fun hasTransmission(transmission: String?): Specification<CarModel?> {
        return Specification<CarModel?> { root: Root<CarModel?>, query: CriteriaQuery<*>?, criteriaBuilder: CriteriaBuilder ->
            criteriaBuilder.equal(
                root.get<Any>("transmission"),
                transmission
            )
        }
    }

    fun priceRange(startingPrice: Double?, endingPrice: Double?): Specification<CarModel?> {
        return Specification { root, _, cb ->
            when {
                startingPrice != null && endingPrice != null ->
                    cb.between(root.get("dailyPrice"), startingPrice, endingPrice)
                startingPrice != null ->
                    cb.greaterThanOrEqualTo(root.get("dailyPrice"), startingPrice)
                endingPrice != null ->
                    cb.lessThanOrEqualTo(root.get("dailyPrice"), endingPrice)
                else -> null
            }
        }
    }

    fun hasAvailableVehicleInDateRange(
        startDate: String,
        endDate: String
    ): Specification<CarModel?> {
        return Specification<CarModel?> { root, query, cb ->

            if (query == null) return@Specification null

            val start = LocalDate.parse(startDate)
            val end = LocalDate.parse(endDate)

            if (end.isBefore(start)) throw IllegalArgumentException("End date must be after start date")

            val startSql = java.sql.Date.valueOf(start)
            val endSql = java.sql.Date.valueOf(end)

            val vehicleSubquery = query.subquery(Long::class.java)
            val vehicleRoot = vehicleSubquery.from(Vehicle::class.java)
            vehicleSubquery.select(vehicleRoot.get<Long>("id"))

            val reservationSubquery = query.subquery(Long::class.java)
            val reservationRoot = reservationSubquery.from(ActiveReservationModel::class.java)
            reservationSubquery.select(reservationRoot.get<Long>("id"))
            reservationSubquery.where(
                cb.equal(reservationRoot.get<Any>("vehicle"), vehicleRoot),
                cb.lessThanOrEqualTo(reservationRoot.get("startDate"), endSql),
                cb.greaterThanOrEqualTo(reservationRoot.get("scheduledEndDate"), startSql)
            )

            val maintenanceSubquery = query.subquery(Long::class.java)
            val maintenanceRoot = maintenanceSubquery.from(MaintenanceRecord::class.java)
            maintenanceSubquery.select(maintenanceRoot.get<Long>("id"))
            maintenanceSubquery.where(
                cb.equal(maintenanceRoot.get<Any>("vehicle"), vehicleRoot),
                cb.lessThanOrEqualTo(maintenanceRoot.get("scheduledMaintenanceDate"), endSql),
                cb.greaterThanOrEqualTo(maintenanceRoot.get("endMaintenanceDate"), startSql)
            )

            vehicleSubquery.where(
                cb.and(
                    cb.equal(vehicleRoot.get<Any>("carModel"), root),
                    cb.not(cb.exists(reservationSubquery)),
                    cb.not(cb.exists(maintenanceSubquery))
                )
            )
            cb.exists(vehicleSubquery)
        }
    }
}
