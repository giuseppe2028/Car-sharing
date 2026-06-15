package org.wa2.reservationservice.services

import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.web.client.RestClient
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.enums.ReservationStatus
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.enums.VehicleSortField
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.networkData.CreateOrderBody
import org.wa2.reservationservice.repositories.ActiveReservationRepository
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.MaintenanceRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.utils.VehicleSpecification
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*


@Service
@Validated
class   VehicleServiceImpl(
    private val vehicleRepository: VehicleRepository,
    private val carModelRepository: CarModelRepository,
    private val reservationRepository: ActiveReservationRepository,
    private val maintenanceService: MaintenanceService,
    private val paymentServiceClientAdapter: PaymentServiceClientAdapter,
    private val userServiceClientAdapter: UserServiceClientAdapter,
    private val genericEventPublisher: GenericEventPublisher,
    @Value("\${SKIP_PAYMENT_CALL:false}") private val skipPaymentCall: Boolean, //just for testing
) : VehicleService {


    private val logger = LoggerFactory.getLogger(CarModelServiceImpl::class.java)

    override fun getAllVehicles(
        limit: Int,
        page: Int,
        availability: Availability?,
        kilometersTravelled: Double?,
        sort: VehicleSortField?,
        order: String?,
        minimumScore: Int?,
        carModel: String?,
        availableFrom: String?,
        availableUntil: String?
    ): Page<AllVehicleDTO> {

        if (kilometersTravelled != null && kilometersTravelled < 0)
            throw ValueOutOfRangeException("Kilometers traveled must be greater than zero")
        if (page < 0 || limit <= 0)
            throw LimitPageNotValidException("Limit and page must be greater than zero")

        // --- SPEC ---
        var spec: Specification<Vehicle?>? = null

        if (kilometersTravelled != null) {
            spec = Specification.where(VehicleSpecification.kilometers_travelled(kilometersTravelled))
        }
        if (minimumScore != null) {
            spec = (spec?.and(VehicleSpecification.minimumScore(minimumScore)))
                ?: Specification.where(VehicleSpecification.minimumScore(minimumScore))
        }
        if (carModel != null) {
            spec = (spec?.and(VehicleSpecification.carModel(carModel)))
                ?: Specification.where(VehicleSpecification.carModel(carModel))
        }
        if (!availableFrom.isNullOrBlank() && !availableUntil.isNullOrBlank()) {
            spec = (spec?.and(VehicleSpecification.availablePeriod(availableFrom, availableUntil)))
                ?: Specification.where(VehicleSpecification.availablePeriod(availableFrom, availableUntil))
        }
        val baseSpec = spec ?: Specification.where<Vehicle?>(null)

        // --- SORT & PAGEABLE ---
        val sortPageable = if (sort == null) {
            Sort.unsorted()
        } else {
            when (order?.lowercase()) {
                "asc" -> Sort.by(Sort.Direction.ASC, sort.field)
                "desc" -> Sort.by(Sort.Direction.DESC, sort.field)
                else -> throw SortNotValidException("order must be 'asc' or 'desc' when sort is provided")
            }
        }
        val pageable = PageRequest.of(page, limit, sortPageable)

        // Caso 1: nessun filtro availability -> mantieni il conteggio del DB
        if (availability == null) {
            val vehiclesPage = vehicleRepository.findAll(baseSpec, pageable)
            val content = vehiclesPage.content.map {
                it.toAllVehilceDTO(getVehicleAvailabilityStatus(it.id).toString())
            }
            return PageImpl(content, pageable, vehiclesPage.totalElements)
        }

        // Caso 2: availability filtrata -> calcola total su TUTTO, poi pagina in memoria
        // (Sì, è più costoso; se diventa un collo di bottiglia, serve query/vista che calcoli availability a livello DB)
        val allMatching = vehicleRepository.findAll(baseSpec, Sort.unsorted())

        val filteredAll = allMatching.filter {
            getVehicleAvailabilityStatus(it.id) == availability
        }

        val total = filteredAll.size.toLong()
        val fromIdx = (page * limit).coerceAtMost(filteredAll.size)
        val toIdx = (fromIdx + limit).coerceAtMost(filteredAll.size)
        val pageSlice = if (fromIdx < toIdx) filteredAll.subList(fromIdx, toIdx) else emptyList()

        val dtoSlice = pageSlice.map {
            it.toAllVehilceDTO(getVehicleAvailabilityStatus(it.id).toString())
        }

        return PageImpl(dtoSlice, pageable, total)
    }


    override fun getVehicle(id: Long): VehicleDTO {
        return vehicleRepository.findVehicleById(id)?.toDTO(getVehicleAvailabilityStatus(id).toString()) ?: throw VehicleNotFoundException("Error: Vehicle with id $id not found")
    }

    override fun insertVehicle(vehicle: CreateVehicleDTO): VehicleDTO {
        if(vehicleRepository.existsByLicensePlate(vehicle.licensePlate) || vehicleRepository.existsByVin(vehicle.vin)) throw DuplicateVehicleException("Error: Vehicle with licensePlate ${vehicle.licensePlate} or vin ${vehicle.vin} already exists")
        val carModel = carModelRepository.findCarModelByModel(vehicle.carModel) ?: throw CarModelNotFoundException("Error: CarModel not found")
        logger.info(vehicle.toString())
        val result = vehicleRepository.save(vehicle.toEntity(carModel = carModel))
        logger.info("Insert vehicle: $result")

        val event = VehicleEvent(
            id = result.id,
            availability = Availability.AVAILABLE.toString(),
            kilometersTravelled = result.kilometersTravelled,
            pendingRepairsFlag = result.pendingRepairs,
            licensePlate = result.licensePlate,
            minimumScore = result.minimumScore,
            pendingCleaning = result.pendingCleaning
        )
        genericEventPublisher.publish(event)

        return result.toDTO(getVehicleAvailabilityStatus(result.id).toString())
    }

    override fun modifyVehicle(vehicle: ModifyVehicleDTO,vehicleId: Long): VehicleDTO {
        logger.info("Modify vehicleId $vehicleId for car model ${vehicle.carModel}")
        if(vehicle.id != vehicleId) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "ID mismatch between path and body")

        val vehicleResult = vehicleRepository.findVehicleById(vehicleId) ?: throw VehicleNotFoundException("Error: Vehicle with id $vehicleId not found")
        val carModel = carModelRepository.findCarModelByModel(vehicle.carModel) ?: throw CarModelNotFoundException("Error: CarModel ${vehicle.carModel} not found")

        val check = vehicleResult.toModifyVehicleDTO().copy(kilometersTravelled = vehicle.kilometersTravelled, pendingRepairs = vehicle.pendingRepairs, pendingCleaning = vehicle.pendingCleaning, minimumScore =
        vehicle.minimumScore)
        if(check != vehicle) throw ForbiddenResourceVehicleException("You are not allowed to edit fields of the vehicle different from availability and kilometersTravelled")

        val result = vehicleRepository.save(vehicle.toEntity(carModel = carModel,vehicle = vehicleResult))
        logger.info("Modify vehicle: $result")

        return result.toDTO(getVehicleAvailabilityStatus(result.id).toString())
    }
    override fun deleteVehicle(vehicleId: Long) {
        if(!vehicleRepository.existsById(vehicleId)) throw VehicleNotFoundException("Error: Vehicle with id $vehicleId not found")

        if (reservationRepository.existsByVehicleId(vehicleId)) {
            throw VehicleHasActiveReservationException("Error: Vehicle with id $vehicleId has active reservations and cannot be deleted")
        }
        vehicleRepository.deleteById(vehicleId)

        logger.info("The vehicle with id $vehicleId was deleted")
    }


    @Transactional
    override fun insertReservation(reservation: CreateReservationDTO, carModelId: Long): InsertedReservationResponseDTO {

        logger.info("AAA ${reservation}");
        //Check if the user exists
        val userResponse = userServiceClientAdapter.getUserById(reservation.userId) ?: throw UserNotFoundException("User Not Found")

        val carModel = carModelRepository.findById(reservation.carModelId)
            .orElseThrow { CarModelNotFoundException("Car model with id ${reservation.carModelId} not found") }

        val assignedVehicle = findBestAvailableVehicle(
            carModelId = reservation.carModelId,
            startDate = reservation.startDate,
            endDate = reservation.scheduledEndDate,
            userReliabilityScore = userResponse.reliabilityScore
        ) ?: throw NoAvailableVehicleException("No available vehicle found for the requested car model and dates")

        if(reservation.startDate.isAfter(reservation.scheduledEndDate)) throw ErrorDateReservationException("Error: Vehicle with id ${assignedVehicle.id} started after scheduled end date or after delivered date")

        if(userResponse.reliabilityScore < assignedVehicle.minimumScore) throw ReliabilityScoreTooLowException("Error: the reliability score is too low for requesting the vehicle")

        if(reservationRepository.findOverlappingReservations(assignedVehicle.id,reservation.startDate,reservation.scheduledEndDate,0)) throw OverlapDateReservationException("Error: Reservation already exists for that date range")

        if (reservation.startDate.isEqual(LocalDate.now())) {
            val now = LocalDateTime.now()
            val pickupDateTime = reservation.startDate.atTime(reservation.pickupTime)

            if (pickupDateTime.isBefore(now)) {
                throw ErrorDateReservationException("Error: Pickup time cannot be in the past")
            }
        }

        val res = reservationRepository.save(reservation.toEntity(assignedVehicle, carModel))

        val paypalUrl = if (skipPaymentCall) {
            "test-paypal-url-${res.id}"
        } else {
            paymentServiceClientAdapter.createOrder(CreateOrderBody(reservationId = res.id, amount = reservation.totalAmount, userId = reservation.userId, billingAddress = reservation.billingAddress, country = reservation.country, zipCode = reservation.zipCode))
                ?: throw PaymentServiceException("Error: Payment service not available")
        }
        return InsertedReservationResponseDTO(paypalUrl,res.toGetCurrentReservationDTO())
    }

    override fun getDatesForVehicle(id: Long): VehicleDatesDTO {
        return reservationRepository.findAllByVehicleId(id)?.toVehicleDatesDTO() ?: throw VehicleNotFoundException("Error: Vehicle with id $id not found")
    }

    override fun getAllAvailableVehicles(reservationId: Long): MutableList<AllVehicleDTO> {
        // Recupera la prenotazione per ottenere il periodo di tempo
        val reservation = reservationRepository.findById(reservationId)
            .orElseThrow { ReservationNotFoundException("Error: Reservation with id $reservationId not found") }

        val userResponse = userServiceClientAdapter.getUserById(reservation.userId)
            ?: throw UserNotFoundException("User Not Found")

        logger.info("Finding available vehicles for reservation $reservationId from ${reservation.startDate} to ${reservation.scheduledEndDate}")

        // Crea la specifica per i veicoli disponibili nel periodo della prenotazione
        // Esclude il veicolo attualmente prenotato per permettere la sostituzione
        var spec: Specification<Vehicle?>? = null

        spec = Specification.where(VehicleSpecification.availablePeriod(
            reservation.startDate.toString(),
            reservation.scheduledEndDate.toString()
        ))

        spec = spec.and(VehicleSpecification.notVehicleId(reservation.vehicle.id)) // Esclude il veicolo corrente

        spec = spec.and(VehicleSpecification.maxMinimumScore(userResponse.reliabilityScore))

        // Recupera tutti i veicoli che soddisfano i criteri
        val availableVehicles = vehicleRepository.findAll(spec ?: Specification.where(null))
            .map { it.toAllVehilceDTO(getVehicleAvailabilityStatus(it.id).toString())}
            .filter { getVehicleAvailabilityStatus(it.id) == Availability.AVAILABLE }
            .toMutableList()

        logger.info("Found ${availableVehicles.size} available vehicles for substitution")

        return availableVehicles
    }

    override fun getUnavailableDates(vehicleId: Long): List<String> {
        val reservations = reservationRepository.findAllByVehicleIdAndStatusIn(
            vehicleId,
            listOf(ReservationStatus.CONFIRMED, ReservationStatus.COMPLETED, ReservationStatus.PENDING)
        )

        val unavailableDates = mutableListOf<String>()

        reservations.forEach { reservation ->
            var currentDate = reservation.startDate
            while (!currentDate.isAfter(reservation.scheduledEndDate)) {
                unavailableDates.add(currentDate.toString())
                currentDate = currentDate.plusDays(1)
            }
        }

        return unavailableDates.distinct().sorted()
    }

        override fun getAvailableVehiclesByCarModel(
                carModelId: Long,
                startDate: LocalDate,
                endDate: LocalDate
        ): List<AllVehicleDTO> {

                val availableVehicles = vehicleRepository.findAvailableVehiclesByCarModelAndDateRange(
                    carModelId, startDate, endDate
                )

                if (availableVehicles.isEmpty()) {
                    logger.warn("No available vehicles found for carModelId=$carModelId between $startDate and $endDate")
                    return emptyList()
                }

                val sortedVehicles = availableVehicles.sortedWith(
                    compareByDescending<Vehicle> { it.kilometersTravelled }
                        //.thenBy { it.nextAvailableDate }
                        .thenBy { it.id }
                )

                return sortedVehicles.map { it.toAllVehilceDTO(getVehicleAvailabilityStatus(it.id).toString()) }
        }

        private fun findBestAvailableVehicle(
            carModelId: Long,
            startDate: LocalDate,
            endDate: LocalDate,
            userReliabilityScore: Int
        ): Vehicle? {
            // Trova tutti i veicoli del car model richiesto
            val availableVehicles = vehicleRepository.findAvailableVehiclesByCarModelAndDateRange(
                carModelId, startDate, endDate
            ).filter {
                getVehicleAvailabilityStatus(it.id) == Availability.AVAILABLE &&
                        it.minimumScore <= userReliabilityScore
            }

            if (availableVehicles.isEmpty()) return null

            // STRATEGIA DI ASSEGNAZIONE:
            // 1. Priorità ai veicoli con più chilometri (per bilanciare l'uso)
            // 2. Poi per data di ultima manutenzione
            // 3. Infine per ID (per consistenza)
            return availableVehicles
                .sortedWith(
                    compareByDescending<Vehicle> { it.kilometersTravelled }
                        //.thenBy { it.nextAvailableDate }
                        .thenBy { it.id }
                )
                .firstOrNull()
        }

    override fun getVehicleAvailabilityStatus(vehicleId: Long): Availability {
        val vehicle = vehicleRepository.findVehicleById(vehicleId)
            ?: throw VehicleNotFoundException("Vehicle with id $vehicleId not found")

        val today = Date()
        val today_local = LocalDate.now()

        val hasPendingMaintenance  = maintenanceService.existsByVehicleIdAndStatusAndScheduledMaintenanceDateLessThanEqual(
            vehicleId,
            Status.ONGOING,
            today
        )

        if(hasPendingMaintenance) {
            return Availability.UNDER_MAINTENANCE
        }

        val hasActiveReservation = reservationRepository.existsByVehicleIdAndStartDateLessThanEqualAndScheduledEndDateGreaterThanEqualAndStatusIn(
            vehicleId,
            today_local,
            today_local,
            listOf(ReservationStatus.CONFIRMED, ReservationStatus.COMPLETED, ReservationStatus.PENDING)
        )
        if (hasActiveReservation) {
           return Availability.RENTED
        }
        return Availability.AVAILABLE
    }
}