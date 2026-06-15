package org.wa2.reservationservice.services

import org.springframework.stereotype.Service
import org.wa2.reservationservice.dtos.AllVehicleDTO
import org.wa2.reservationservice.dtos.OptimizedVehicleDTO
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.enums.VehicleRecommendation
import org.wa2.reservationservice.exceptions.ReservationNotFoundException
import org.wa2.reservationservice.repositories.*
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.*
import kotlin.math.abs

@Service
class VehicleOptimizationServiceImpl(
    private val vehicleRepository: VehicleRepository,
    private val reservationRepository: ActiveReservationRepository,
    private val pastReservationRepository: PastReservationRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val vehicleService: VehicleService
) : VehicleOptimizationService {

    override fun getOptimizedVehiclesForReassignment(reservationId: Long): List<OptimizedVehicleDTO> {
        val reservation = reservationRepository.findById(reservationId)
            .orElseThrow { ReservationNotFoundException("Reservation not found") }

        val availableVehicles = vehicleService.getAllAvailableVehicles(reservation.id)

        return availableVehicles.map { vehicle ->
            calculateOptimizationMetrics(vehicle, reservation)
        }.sortedByDescending { it.optimizationScore }
    }

    private fun calculateOptimizationMetrics(
        vehicle: AllVehicleDTO,
        reservation: ActiveReservationModel
    ): OptimizedVehicleDTO {
        val now = LocalDate.now()
        val reservationDays = ChronoUnit.DAYS.between(
            reservation.startDate,
            reservation.scheduledEndDate
        )

        val fleetAverageKm = vehicleRepository.findAverageKilometers()
        val mileageScore = calculateMileageScore(vehicle.kilometersTravelled, fleetAverageKm)

        val daysSinceLastUse = calculateDaysSinceLastUse(vehicle.id)
        val utilizationScore = calculateUtilizationScore(daysSinceLastUse)

        val upcomingMaintenanceModel = maintenanceRepository
            .findNextActiveMaintenance(vehicle.id)

        val upcomingMaintenance = upcomingMaintenanceModel?.scheduledMaintenanceDate
            ?.toInstant()
            ?.atZone(ZoneId.systemDefault())
            ?.toLocalDate()

        val maintenanceScore = calculateMaintenanceScore(upcomingMaintenance, reservationDays)

        val availabilityScore = calculateAvailabilityScore(vehicle)

        val optimizationScore = (
                mileageScore * 0.30 +      // Bilanciamento chilometraggio flotta
                        utilizationScore * 0.35 +   // Massimizzazione utilizzo veicoli sottoutilizzati
                        maintenanceScore * 0.25 +   // Compatibilità con manutenzione
                        availabilityScore * 0.10    // Disponibilità immediata
                )

        val (recommendation, reason) = determineRecommendation(
            optimizationScore,
            vehicle,
            daysSinceLastUse,
            upcomingMaintenance,
            fleetAverageKm
        )

        return OptimizedVehicleDTO(
            id = vehicle.id,
            licensePlate = vehicle.licensePlate,
            carModel = vehicle.carModel,
            availability = vehicle.availability,
            kilometersTravelled = vehicle.kilometersTravelled,
            minimumScore = vehicle.minimumScore,
            pendingCleaning = vehicle.pendingCleaning,
            pendingRepairs = vehicle.pendingRepairs,
            optimizationScore = optimizationScore,
            mileageScore = mileageScore,
            utilizationScore = utilizationScore,
            maintenanceScore = maintenanceScore,
            availabilityScore = availabilityScore,
            daysSinceLastUse = daysSinceLastUse,
            averageDailyKm = calculateAverageDailyKmFromHistory(vehicle.id),
            upcomingMaintenanceInDays = upcomingMaintenance?.let {
                ChronoUnit.DAYS.between(now, it)
            },
            totalReservationsLast30Days = calculateReservationsLast30Days(vehicle.id),
            recommendation = recommendation,
            reasonForRecommendation = reason
        )
    }

    /**
     * Calcola il punteggio basato sul chilometraggio rispetto alla media della flotta.
     * Favorisce veicoli con km inferiori per bilanciare l'usura.
     */
    private fun calculateMileageScore(vehicleKm: Double, fleetAverage: Double): Double {
        val percentageOfAverage = (vehicleKm / fleetAverage) * 100

        return when {
            vehicleKm < fleetAverage * 0.7 -> 100.0
            vehicleKm < fleetAverage * 0.85 -> 90.0
            vehicleKm < fleetAverage -> 80.0
            vehicleKm < fleetAverage * 1.15 -> 60.0
            vehicleKm < fleetAverage * 1.30 -> 40.0
            vehicleKm < fleetAverage * 1.50 -> 25.0
            else -> 10.0
        }
    }

    /**
     * Calcola il punteggio di utilizzo basato sui giorni dall'ultimo uso.
     * Favorisce veicoli inutilizzati da più tempo per massimizzare l'utilizzo della flotta.
     */
    private fun calculateUtilizationScore(daysSinceLastUse: Long?): Double {
        return when (daysSinceLastUse) {
            null -> 100.0
            in 0..2 -> 20.0
            in 3..5 -> 40.0
            in 6..10 -> 70.0
            in 11..20 -> 90.0
            in 21..30 -> 100.0
            else -> 95.0
        }
    }

    /**
     * Calcola il punteggio di manutenzione considerando la compatibilità
     * con la durata della prenotazione.
     */
    private fun calculateMaintenanceScore(
        nextMaintenance: LocalDate?,
        reservationDays: Long
    ): Double {
        if (nextMaintenance == null) return 100.0

        val daysToMaintenance = ChronoUnit.DAYS.between(LocalDate.now(), nextMaintenance)

        return when {
            daysToMaintenance > reservationDays + 21 -> 100.0
            daysToMaintenance > reservationDays + 14 -> 90.0
            daysToMaintenance > reservationDays + 7 -> 75.0
            daysToMaintenance > reservationDays -> 50.0
            daysToMaintenance > reservationDays - 3 -> 25.0
            daysToMaintenance > 0 -> 10.0
            else -> 0.0
        }
    }

    /**
     * Calcola il punteggio di disponibilità basato sulle condizioni del veicolo.
     */
    private fun calculateAvailabilityScore(vehicle: AllVehicleDTO): Double {
        var score = 100.0

        if (vehicle.pendingCleaning) score -= 25.0
        if (vehicle.pendingRepairs) score -= 40.0

        return maxOf(0.0, score)
    }

    /**
     * Determina la raccomandazione finale basata su tutti i fattori.
     */
    private fun determineRecommendation(
        score: Double,
        vehicle: AllVehicleDTO,
        daysSinceLastUse: Long?,
        upcomingMaintenance: LocalDate?,
        fleetAverage: Double
    ): Pair<VehicleRecommendation, String> {

        val reasons = mutableListOf<String>()
        val kmPercentage = (vehicle.kilometersTravelled / fleetAverage * 100).toInt()

        when {
            score >= 85 -> {
                when {
                    daysSinceLastUse != null && daysSinceLastUse > 15 ->
                        reasons.add("Excellent choice - maximizes fleet utilization (unused for ${daysSinceLastUse} days)")

                    vehicle.kilometersTravelled < fleetAverage * 0.85 ->
                        reasons.add("Excellent choice - helps balance fleet wear (${kmPercentage}% of fleet average)")

                    else ->
                        reasons.add("Excellent choice - optimal across all metrics")
                }
                return VehicleRecommendation.EXCELLENT to reasons.joinToString(". ")
            }

            score >= 70 -> {
                reasons.add("Good choice for this reservation")

                if (upcomingMaintenance != null) {
                    val daysToMaintenance = ChronoUnit.DAYS.between(LocalDate.now(), upcomingMaintenance)
                    if (daysToMaintenance < 21) {
                        reasons.add("maintenance scheduled in ${daysToMaintenance} days")
                    }
                }

                if (vehicle.kilometersTravelled > fleetAverage) {
                    reasons.add("${kmPercentage}% of fleet average mileage")
                }

                return VehicleRecommendation.GOOD to reasons.joinToString(", ")
            }

            score >= 50 -> {
                reasons.add("Acceptable option")

                if (vehicle.pendingCleaning) reasons.add("requires cleaning")
                if (vehicle.pendingRepairs) reasons.add("requires repairs")

                if (reasons.size == 1) {
                    reasons.add("consider better alternatives if available")
                }

                return VehicleRecommendation.ACCEPTABLE to reasons.joinToString(" but ")
            }

            else -> {
                if (upcomingMaintenance != null) {
                    val daysToMaintenance = ChronoUnit.DAYS.between(LocalDate.now(), upcomingMaintenance)
                    if (daysToMaintenance < 7) {
                        reasons.add("Avoid - maintenance conflict (in ${daysToMaintenance} days)")
                    }
                }

                if (vehicle.kilometersTravelled > fleetAverage * 1.5) {
                    reasons.add("Avoid - very high mileage (${kmPercentage}% of fleet average)")
                }

                if (vehicle.pendingRepairs) {
                    reasons.add("Avoid - requires repairs")
                }

                if (reasons.isEmpty()) {
                    reasons.add("Avoid - suboptimal for fleet efficiency")
                }

                return VehicleRecommendation.AVOID to reasons.joinToString("; ")
            }
        }
    }

    private fun calculateAverageDailyKmFromHistory(vehicleId: Long): Double? {
        val pastReservations = pastReservationRepository.findByVehicle_Id(vehicleId)

        if (pastReservations.isEmpty()) return null

        var totalDays = 0L

        for (reservation in pastReservations) {
            val days = ChronoUnit.DAYS.between(
                reservation.startDate,
                reservation.deliveredDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            ).coerceAtLeast(1)

            totalDays += days
        }

        return if (totalDays > 0) {
            pastReservations.firstOrNull()?.vehicle?.kilometersTravelled?.div(totalDays.toDouble())
        } else null
    }

    private fun calculateDaysSinceLastUse(vehicleId: Long): Long? {
        val lastDeliveryDate = pastReservationRepository.findLastDeliveryDate(vehicleId)
        return lastDeliveryDate?.let {
            val lastDeliveryLocalDate = it.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            ChronoUnit.DAYS.between(lastDeliveryLocalDate, LocalDate.now())
        }
    }

    private fun calculateReservationsLast30Days(vehicleId: Long): Int {
        val thirtyDaysAgo = Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000)
        return pastReservationRepository.countReservationsSince(vehicleId, thirtyDaysAgo)
    }
}