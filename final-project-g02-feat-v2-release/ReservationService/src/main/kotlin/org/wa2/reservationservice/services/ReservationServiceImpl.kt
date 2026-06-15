package org.wa2.reservationservice.services

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.wa2.reservationservice.dtos.AnalyticsDTOs.*
import org.wa2.reservationservice.dtos.EmailDetails
import org.wa2.reservationservice.dtos.MaintenanceEvent
import org.wa2.reservationservice.dtos.ReassignVehicleResponse
import org.wa2.reservationservice.dtos.ReservationDTOs.*
import org.wa2.reservationservice.dtos.ReservationEvent
import org.wa2.reservationservice.entities.ActiveReservationModel
import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.entities.PastReservationModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.Availability
import org.wa2.reservationservice.enums.ReservationStatus
import org.wa2.reservationservice.enums.Status
import org.wa2.reservationservice.exceptions.*
import org.wa2.reservationservice.networkData.UserModifyElegibilityRequest
import org.wa2.reservationservice.repositories.*
import org.wa2.reservationservice.utils.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.*
import kotlin.math.round


@Service
@Validated
class ReservationServiceImpl(
    private val reservationRepository: ActiveReservationRepository,
    private val pastReservationRepository: PastReservationRepository,
    private val vehicleRepository: VehicleRepository,
    private val userServiceClient: UserServiceClientAdapter,
    private val paymentServiceClient: PaymentServiceClientAdapter,
    private val emailService: EmailService,
    private val maintenanceService: MaintenanceService,
    private val pastDefectRepository: PastDefectRepository,
    private val activeReservationRepository: ActiveReservationRepository,
    //private val kafkaTemplate: KafkaTemplate<String, ReservationEvent>,
    private val genericEventPublisher: GenericEventPublisher,
    private val vehicleServiceImpl: VehicleServiceImpl

):ReservationService {

    private val logger = LoggerFactory.getLogger(ReservationServiceImpl::class.java)

    override fun getCurrentReservations(userId: Long, limit: Int, page: Int): Page<GetCurrentReservationsDTO> {

        if(limit <= 0 || page < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")

        //Check if the user exists
        val user = userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        val pageable = PageRequest.of(page, limit)
        val res = reservationRepository.findAllByUserId(userId,pageable).map { it.toGetCurrentReservationsDTO(user.username) }
        logger.debug("method: GET, name: current reservation request, status: succeeded, with:{}", res)
        return res
    }

    override fun getSpecificReservation(userId: Long, reservationId: Long): GetCurrentReservationDTO {

        //Check if the user exists
        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        val res = reservationRepository.findActiveReservationModelByUserIdAndId(userId,reservationId)
            ?.toGetCurrentReservationDTO() ?: throw ReservationNotFoundException("Reservation not found")
        logger.debug("method: GET, name: specific reservation request, status: succeeded, with:{}", res)
        return res
    }

    override fun getActiveReservation(reservationId: Long): GetCurrentReservationDTO? {
        val res = reservationRepository.findActiveReservationModelById(reservationId)
            ?.toGetCurrentReservationDTO() ?: throw ReservationNotFoundException("Reservation not found")
        logger.debug("method: GET, name: active reservation request, status: succeeded, with:{}", res)
        return res
    }

    @Transactional
    override fun deleteCurrentReservation(userId: Long, reservationId: Long) {

        //Check if the user exists
        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        val currentReservation = reservationRepository.findByIdAndUserId(reservationId, userId)
            ?: throw ReservationNotFoundException("Reservation not found")

        val pastReservation = PastReservationModel(
            id = currentReservation.id,
            startDate = currentReservation.startDate,
            scheduledEndDate = currentReservation.scheduledEndDate,
            deliveredDate = Date(),
            pickupAddress = currentReservation.pickupAddress,
            pickoffAddress = currentReservation.pickoffAddress,
            userId = currentReservation.userId,
            vehicle = currentReservation.vehicle,
            hasDamage = false,
            status = ReservationStatus.DELETED,
            evaluationDescription = "This reservation was deleted."
        )

        pastReservationRepository.save(pastReservation)

        reservationRepository.deleteActiveReservationModelById(reservationId)

        val delivered: Date = pastReservation.deliveredDate
        val deliveredLocalDate: LocalDate? =
            delivered.toInstant()
                .atZone(ZoneId.systemDefault()) // oppure ZoneId.of("UTC")
                .toLocalDate()


        val event = ReservationEvent(
            id = pastReservation.id,
            userId = pastReservation.userId,
            vehicleId = pastReservation.vehicle?.id,
            licensePlate = pastReservation.vehicle?.licensePlate,
            carModel = pastReservation.vehicle?.carModel?.model,
            pickupAddress = pastReservation.pickupAddress,
            dropoffAddress = pastReservation.pickoffAddress,
            startDate = pastReservation.startDate,
            scheduledEndDate = pastReservation.scheduledEndDate,
            deliveredDate = deliveredLocalDate!!,
            status = pastReservation.status.name,
            evaluationScore = pastReservation.vehicleEvaluation,
            evaluationDescription = pastReservation.evaluationDescription,
            event = "ReservationDeletedByUser",
            kilometersTravelled = 0.0
        )
        //kafkaTemplate.send("reservations.public.past_reservation", event.id.toString(), event)
        genericEventPublisher.publish(event)
        logger.info("method: DELETE, name: delete current reservation request status: succeeded")
    }

    @Transactional
    override fun deletePastReservation(userId: Long, reservationId: Long) {
        //Check if the user exists
        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        pastReservationRepository.findPastReservationByIdAndUserId(reservationId, userId)
            ?: throw ReservationNotFoundException("Reservation not found")

        pastReservationRepository.deletePastReservationModelById(reservationId)

        logger.info("method: DELETE, name: delete past reservation request status: succeeded")
    }


    //checkout
    @Transactional
    override fun patchCurrentSpecificReservation(userId: Long, reservationId: Long, reservation: ModifyCurrentReservationDTO):CheckoutResponseDTO {

        //Check if the user exists
        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        val currentReservation = reservationRepository.findActiveReservationModelByUserIdAndId(userId,reservationId) ?: throw ReservationNotFoundException("Reservation not found")

        val vehicle = currentReservation.vehicle

        logger.info("Before modification Vehicle: {}", vehicle.kilometersTravelled)

        if (reservation.kilometersDriven < 0) throw InvalidKilometesDriven("Kilometers driven cannot be negative")

        if (reservation.vehicleEvaluationDescription.isBlank()) {
            throw IllegalArgumentException("Vehicle evaluation description is required")
        }

        if (reservation.vehicleEvaluation < 1 || reservation.vehicleEvaluation > 10) {
            throw IllegalArgumentException("Vehicle evaluation must be between 1 and 10")
        }

        if (reservation.cleanlinessScore < 1 || reservation.cleanlinessScore > 10) {
            throw IllegalArgumentException("Cleanliness score must be between 1 and 10")
        }

        if (reservation.hasDamage && reservation.damageAssessment.isNullOrBlank()) {
            throw IllegalArgumentException("Damage assessment description is required when damage is reported")
        }

        if (!reservation.staffNotes.isNullOrBlank() && reservation.staffNotes.length > 1000) {
            throw IllegalArgumentException("Staff notes cannot exceed 1000 characters")
        }

        val currentDate = Date()
        if (reservation.actualReturnDate.after(currentDate)) {
            throw IllegalArgumentException("Actual return date cannot be in the future")
        }

        vehicle.kilometersTravelled += reservation.kilometersDriven

        var latestMaintenanceEndDate: Date? = null
        val createdMaintenanceRecords = mutableListOf<MaintenanceRecord>()

        reservation.maintenanceRecords.forEach { maintenanceRequest ->
            if (maintenanceRequest.scheduledMaintenanceDate.before(reservation.actualReturnDate)) {
                throw IllegalArgumentException("Scheduled maintenance date cannot be before actual return date")
            }

            val maintenanceRecord = MaintenanceRecord(
                vehicle = vehicle,
                requestMaintenanceDate = reservation.actualReturnDate,
                scheduledMaintenanceDate = maintenanceRequest.scheduledMaintenanceDate,
                endMaintenanceDate = maintenanceRequest.endMaintenanceDate,
                description = maintenanceRequest.description,
            )

            vehicle.addMaintenanceRecord(maintenanceRecord)
            createdMaintenanceRecords.add(maintenanceRecord)
            val event = MaintenanceEvent(
                id = maintenanceRecord.id,
                event = "MaintenanceUpserted",
                vehicle_id = maintenanceRecord.vehicle?.id.toString(),
                request_date = maintenanceRecord.requestMaintenanceDate.time,
                end_date = maintenanceRecord.endMaintenanceDate.time,
                description = maintenanceRecord.description,
                status  = MaintenanceUtils.calculateStatus(maintenanceRecord).name,
                scheduled_maintenance_date = maintenanceRecord.scheduledMaintenanceDate.toString()
            )
            genericEventPublisher.publish(event);

            // Track the latest scheduled maintenance date
            if (latestMaintenanceEndDate == null ||
                maintenanceRequest.scheduledMaintenanceDate.after(latestMaintenanceEndDate)) {
                latestMaintenanceEndDate = maintenanceRequest.scheduledMaintenanceDate
            }
        }

        vehicleRepository.save(vehicle)

        var affectedReservationsCount = 0
        var reassignmentWarning: String? = null

        if (latestMaintenanceEndDate != null && createdMaintenanceRecords.isNotEmpty()) {
            val nextAvailableLocalDate = latestMaintenanceEndDate!!.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            val affectedReservations = reservationRepository.findReservationsAffectedByDelayedAvailability(
                vehicle.id,
                nextAvailableLocalDate,
                reservationId
            )

            if (affectedReservations.isNotEmpty()) {
                affectedReservationsCount = affectedReservations.size

                affectedReservations.forEach { affectedReservation ->
                    affectedReservation.reassignmentRequired = true
                }
                reservationRepository.saveAll(affectedReservations)

                reassignmentWarning = "Warning: $affectedReservationsCount reservation(s) for this vehicle " +
                        "are affected by scheduled maintenance and require reassignment."
            }
        }

        val pastReservation = PastReservationModel(
            id = currentReservation.id,
            startDate = currentReservation.startDate,
            scheduledEndDate = currentReservation.scheduledEndDate,
            deliveredDate = reservation.actualReturnDate,
            pickupAddress = currentReservation.pickupAddress,
            pickoffAddress = currentReservation.pickoffAddress,
            userId = currentReservation.userId,
            vehicle = currentReservation.vehicle,
            vehicleEvaluation = reservation.vehicleEvaluation,
            kilometersDriven = reservation.kilometersDriven,
            finalKilometers = vehicle.kilometersTravelled,
            cleanlinessScore = reservation.cleanlinessScore,
            cleanlinessNotes = reservation.cleanlinessNotes,
            damageAssessment = reservation.damageAssessment,
            hasDamage = reservation.hasDamage,
            staffNotes = reservation.staffNotes,
            status = ReservationStatus.COMPLETED,
            evaluationDescription = reservation.vehicleEvaluationDescription
        )

        pastReservationRepository.save(pastReservation)

        reservationRepository.deleteActiveReservationModelById(reservationId)

        val eligibility = userServiceClient.getEligibility(userId) ?: throw UserNotFoundException("User not found")

        val reliabilityImpact = Utils.calculateReliabilityImpact(
                baseScore = reservation.vehicleEvaluation,
                cleanlinessScore = reservation.cleanlinessScore,
                hasDamage = reservation.hasDamage,
                isLateReturn = reservation.actualReturnDate.after(
                    Date.from(currentReservation.scheduledEndDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                )
        )

        val newScore = Utils.calculateNewScore(
            eligibility.reliabilityScore,
            eligibility.numRentals,
            reliabilityImpact
        )

        val res = userServiceClient.patchEligibility(userId, UserModifyElegibilityRequest(userId,newScore,eligibility.numRentals+1))

        logger.info("method: PATCH, user id: {} response from user apis: {}", userId,res)

        val reliabilityImpactMessage = when {
            reliabilityImpact > reservation.vehicleEvaluation -> "Improved due to excellent car condition"
            reliabilityImpact < reservation.vehicleEvaluation -> "Reduced due to cleanliness/damage issues"
            else -> "Maintained based on car condition"
        }

            val delivered: Date = pastReservation.deliveredDate
            val deliveredLocalDate: LocalDate =
                delivered.toInstant()
                    .atZone(ZoneId.systemDefault()) // oppure ZoneId.of("UTC")
                    .toLocalDate()

            val event = ReservationEvent(
                id = pastReservation.id,
                userId = pastReservation.userId,
                vehicleId = pastReservation.vehicle?.id,
                licensePlate = pastReservation.vehicle?.licensePlate,
                carModel = pastReservation.vehicle?.carModel?.model,
                pickupAddress = pastReservation.pickupAddress,
                dropoffAddress = pastReservation.pickoffAddress,
                startDate = pastReservation.startDate,
                scheduledEndDate = pastReservation.scheduledEndDate,
                deliveredDate = deliveredLocalDate,
                status = pastReservation.status.name,
                evaluationScore = pastReservation.vehicleEvaluation,
                evaluationDescription = pastReservation.evaluationDescription,
                event = "ReservationCompletedByUser",
                kilometersTravelled = reservation.kilometersDriven
            )
            genericEventPublisher.publish(event);

        return CheckoutResponseDTO(
            message = "Car checkout completed successfully with detailed assessment",
            reservationId = reservationId,
            vehicleId = vehicle.id,
            customerReliabilityImpact = reliabilityImpactMessage,
            affectedReservationsCount = affectedReservationsCount,
            reassignmentWarning = reassignmentWarning,
            maintenanceRequired = createdMaintenanceRecords.isNotEmpty(),
            maintenanceRecordsCreated = createdMaintenanceRecords.size
        )
    }

    override fun getPastReservation(reservationId: Long, userId: Long): GetPastReservationDTO {
        //Check if the user exists
        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        val res =  pastReservationRepository.findPastReservationByIdAndUserId(reservationId,userId)?.toGetPastReservationDTO()
            ?: throw ReservationNotFoundException("Reservation not found")
        logger.debug("method: GET, name: past reservation request, status: succeded, with:{}", res)
        return res
    }

    override fun getPastReservations(
        userId: Long,
        limit:Int,
        page: Int,
        startDate: Date?,
        scheduledEndDate: Date?,
        pickupAddress:String?,
        pickoffAddress:String?,
        sort: ReservationSortField?,
        order:String?
    ): Page<GetPastReservationsDTO> {

        if(limit <= 0 || page < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")
        //Check if the user exists
        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

        val sortPageable = if (sort == null) {
            Sort.unsorted()
        } else {
            when (order?.lowercase()) {
                "asc" -> Sort.by(Sort.Direction.ASC, sort.field)
                "desc" -> Sort.by(Sort.Direction.DESC, sort.field)
                else -> throw SortNotValidException("order must be 'asc' or 'desc' when sort is provided")
            }
        }

        val pageable = PageRequest.of(page, limit,sortPageable)

        var spec:Specification<PastReservationModel?> = Specification.where(PastReservationSpecification.hasUser(userId))

        if (!pickupAddress.isNullOrBlank()) {
            spec = spec.and(PastReservationSpecification.hasStartAddress(pickupAddress))
        }

        if (!pickoffAddress.isNullOrBlank()) {
            spec = spec.and(PastReservationSpecification.hasEndAddress(pickoffAddress))
        }

        spec =  spec.and(PastReservationSpecification.dataRange(startDate,scheduledEndDate))


        val res = pastReservationRepository.findAll(spec,pageable).map { it.toGetPastReservationsDTO() }
        logger.debug("method: GET, name: past reservations request, status: succeeded, with:{}", res)
        return res
    }

    override fun getPastReservationsAdmin(
        limit:Int,
        page: Int,
        username:String?,
        model:String?,
        startDate: Date?,
        scheduledEndDate: Date?,
        pickupAddress:String?,
        pickoffAddress:String?,
        sort: ReservationSortField?,
        order:String?
    ): Page<GetPastReservationsDTO> {

        if(limit <= 0 || page < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")

        val sortPageable = if (sort == null) {
            Sort.unsorted()
        } else {
            when (order?.lowercase()) {
                "asc" -> Sort.by(Sort.Direction.ASC, sort.field)
                "desc" -> Sort.by(Sort.Direction.DESC, sort.field)
                else -> throw SortNotValidException("order must be 'asc' or 'desc' when sort is provided")
            }
        }

        var spec:Specification<PastReservationModel?> = Specification.where { root, query, cb -> cb.conjunction() }

        if (!pickupAddress.isNullOrBlank()) {
            spec = spec.and(PastReservationSpecification.hasStartAddress(pickupAddress))
        }

        if (!pickoffAddress.isNullOrBlank()) {
            spec = spec.and(PastReservationSpecification.hasEndAddress(pickoffAddress))
        }

        if (!username.isNullOrBlank()) {
            val user = userServiceClient.getUserByUsername(username)?: throw UserNotFoundException("User not found")
            spec = spec.and(PastReservationSpecification.hasUser(user.id))
        }

        if (!model.isNullOrBlank()) {
            spec = spec.and(PastReservationSpecification.hasModel(model))
        }


        spec =  spec.and(PastReservationSpecification.dataRange(startDate, scheduledEndDate))


        val pageable = PageRequest.of(page, limit,sortPageable)
        val res = pastReservationRepository.findAll(spec,pageable).map { it.toGetPastReservationsDTO() }

        logger.debug("method: GET, name: past reservations request (Admin), status: succeded, with:{}", res)

        return res
    }

    override fun getCurrentReservationsAdmin(
        limit:Int,
        page: Int,
        username:String?,
        model:String?,
        startDate: Date?,
        scheduledEndDate: Date?,
        pickupAddress:String?,
        pickoffAddress:String?,
        sort: ReservationSortField?,
        order:String?
    ): Page<GetCurrentReservationsDTO> {
        if(limit <= 0 || page < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")

        val sortPageable = if (sort == null) {
            Sort.unsorted()
        } else {
            when (order?.lowercase()) {
                "asc" -> Sort.by(Sort.Direction.ASC, sort.field)
                "desc" -> Sort.by(Sort.Direction.DESC, sort.field)
                else -> throw SortNotValidException("order must be 'asc' or 'desc' when sort is provided")
            }
        }

        var spec:Specification<ActiveReservationModel?> = Specification.where { root, query, cb -> cb.conjunction() }

        if (!pickupAddress.isNullOrBlank()) {
            spec = spec.and(CurrentReservationSpecification.hasStartAddress(pickupAddress))
        }

        if (!pickoffAddress.isNullOrBlank()) {
            spec = spec.and(CurrentReservationSpecification.hasEndAddress(pickoffAddress))
        }

        if (!username.isNullOrBlank()) {
            val user = userServiceClient.getUserByUsername(username)?: throw UserNotFoundException("User not found")
            spec = spec.and(CurrentReservationSpecification.hasUser(user.id))
        }

        if (!model.isNullOrBlank()) {
            spec = spec.and(CurrentReservationSpecification.hasModel(model))
        }


        spec =  spec.and(CurrentReservationSpecification.dataRange(startDate, scheduledEndDate))


        val pageable = PageRequest.of(page, limit,sortPageable)
        val res = reservationRepository.findAll(spec,pageable).map {
            val user = userServiceClient.getUserById(it.userId) ?: throw UserNotFoundException("User not found")
            it.toGetCurrentReservationsDTO(user.username)
        }

        logger.info("method: GET, name: current reservations request (Admin), status: succeded, with:{}", res)

        return res
    }

    override fun putCurrentReservation(
        userId: Long,
        reservationId: Long,
       @Validated reservationDTO: GetCurrentReservationDTO
    ): GetCurrentReservationDTO {

        val reservation = reservationRepository.findById(reservationId).orElseThrow{
            ReservationNotFoundException("Reservation with id $reservationId not found")
        }

        userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")


        if(userId != reservation.userId) throw UserMismatchException("User $userId mismatch")


        if(
            reservationDTO.userId != reservation.userId ||
            reservationDTO.vehicleId != reservation.vehicle.id
        )throw NotAllowedException("Not allowed to modify some fileds of reservation")

        if(reservationDTO.startDate.isAfter(reservationDTO.scheduledEndDate)) throw ErrorDateReservationException("Error: Vehicle with id ${reservationDTO.vehicleId} started after scheduled end date or after delivered date")

        val vehicle = vehicleRepository.findById(reservationDTO.vehicleId).orElseThrow { VehicleNotFoundException("Vehicle not found") }

        if(reservationRepository.findOverlappingReservations(
                reservationDTO.vehicleId, reservation.startDate, reservation.scheduledEndDate, reservationId
            )) throw OverlapDateReservationException("Error: Reservation already exists for that date range")

        val res = reservationRepository.save(reservationDTO.toEntity(vehicle))

        logger.info("method: PUT, name: modify current reservation request status: succeeded, {}", res)

        return res.toGetCurrentReservationDTO()
    }

    override fun setCancelled(reservationId: Long) {
        ( reservationRepository.findById(reservationId).orElseThrow{
            ReservationNotFoundException("Reservation with id $reservationId not found")
        }).status = ReservationStatus.DELETED
    }

    override fun setCompleted(reservationId: Long) {
        ( reservationRepository.findById(reservationId).orElseThrow{
            ReservationNotFoundException("Reservation with id $reservationId not found")
        }).status = ReservationStatus.COMPLETED
    }

    override fun getSummaryPastReservation(reservationId: Long): SummaryPastReservationDTO {
        logger.info("BBBBB: {}, ", reservationId)

        val reservation = pastReservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFoundException("Past Reservation not found")
        logger.info("CCCCC: {}, ", reservation)

        val summary = paymentServiceClient.getSummary(reservationId)
            ?: throw PaymentServiceException("Error: Payment service not available")
        logger.info("AAAAA: {}, {}", reservation, reservationId)

        return SummaryPastReservationDTO(
            id = reservation.id,
            startDate = reservation.startDate,
            scheduledEndDate = reservation.scheduledEndDate,
            releaseDate = reservation.deliveredDate,
            pickupAddress = reservation.pickupAddress,
            pickoffAddress = reservation.pickoffAddress,
            userId = reservation.userId,
            vehicleId = reservation.vehicle?.id ?: throw VehicleNotFoundException("Vehicle not found"),
            amount = summary.amount,
            paymentStatus = summary.paymentStatus,
            billingAddress = summary.billingAddress,
            country = summary.country,
            zipCode = summary.zipCode,
            paymentSystem = summary.paymentSystem,
            reservationStatus = reservation.status.toString()

        )
    }

    override fun getSummaryActiveReservation(reservationId: Long): SummaryActiveReservationDTO {

        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFoundException("Active Reservation not found")

        val summary = paymentServiceClient.getSummary(reservationId)
            ?: throw PaymentServiceException("Error: Payment service not available")

        return SummaryActiveReservationDTO(
            id = reservation.id,
            startDate = reservation.startDate,
            scheduledEndDate = reservation.scheduledEndDate,
            releaseDate = reservation.releaseDate,
            pickupAddress = reservation.pickupAddress,
            pickoffAddress = reservation.pickoffAddress,
            userId = reservation.userId,
            vehicleId = reservation.vehicle.id,
            amount = summary.amount,
            paymentStatus = summary.paymentStatus,
            billingAddress = summary.billingAddress,
            country = summary.country,
            zipCode = summary.zipCode,
            paymentSystem = summary.paymentSystem,
            reservationStatus = reservation.status.toString(),
            pickupTime = reservation.pickupTime
        )
    }

    override fun moveFromCurrentToPast() {

        val tenMinutesAgo = LocalDateTime.now().minusMinutes(10)
        val reservations = reservationRepository.findAllByStatus(ReservationStatus.PENDING)



        reservations
            .filter {
            it.createdAt.isBefore(tenMinutesAgo)
            }
            .forEach {
            val pastReservation = PastReservationModel(
                id = it.id,
                startDate = it.startDate,
                scheduledEndDate = it.scheduledEndDate,
                deliveredDate = Date(),
                pickupAddress = it.pickupAddress,
                pickoffAddress = it.pickoffAddress,
                userId = it.userId,
                vehicle = it.vehicle,
                hasDamage = false,
                status = ReservationStatus.DELETED,
                evaluationDescription = "THIS IS NOT POSSIBLE ANYMORE"
            )

            pastReservationRepository.save(pastReservation)
            reservationRepository.deleteById(it.id)
            logger.info("move from current to past reservations request status: succeeded")
        }

    }

    @Transactional
    override fun deleteCurrentReservationByStaff(userId: Long, reservationId: Long, reason: String) {
        logger.info("Staff cancelling reservation $reservationId for user $userId with reason: $reason")

        // Verifica che la prenotazione esista e appartenga all'utente
        val reservation = reservationRepository.findByIdAndUserId(reservationId, userId)
            ?: throw ReservationNotFoundException("Error: Reservation with id $reservationId for user $userId not found")

        // Verifica che la prenotazione sia in uno stato cancellabile
        if (reservation.releaseDate != null) {
            throw ReservationAlreadyCompletedException("Error: Reservation with id $reservationId is already completed and cannot be cancelled")
        }

        // Se la prenotazione è già iniziata, potrebbe essere necessario un controllo aggiuntivo
        if (reservation.startDate.isBefore(LocalDate.now())) {
            throw ReservationCancellationException("Staff is cancelling an already started reservation $reservationId")
        }

        try {

            val user = userServiceClient.getUserById(userId) ?: throw UserNotFoundException("User not found")

            val currentReservation = reservationRepository.findByIdAndUserId(reservationId, userId)
                ?: throw ReservationNotFoundException("Reservation not found")

            val pastReservation = PastReservationModel(
                id = currentReservation.id,
                startDate = currentReservation.startDate,
                scheduledEndDate = currentReservation.scheduledEndDate,
                deliveredDate = Date(),
                pickoffAddress = currentReservation.pickoffAddress,
                vehicle = currentReservation.vehicle,
                status = ReservationStatus.CANCELED, //STAFF
                userId = currentReservation.userId,
                evaluationDescription = reason, //STAFF REASON FOR DELETING
                hasDamage = false,
            )

            pastReservationRepository.save(pastReservation)

            reservationRepository.deleteActiveReservationModelById(reservationId)

            // Invio email di cancellazione
            val emailDetails = EmailDetails(
                recipient = user.mail, // Assumendo che l'oggetto user abbia un campo email
                subject = "Reservation Cancelled - ID: $reservationId",
                msgBody = Utils.buildCancellationEmailBody(currentReservation, reason)
            )

            val emailResult = emailService.sendSimpleMail(emailDetails)
            logger.info("Email cancellation notification sent to user $userId: $emailResult")

            logger.info("Staff successfully cancelled reservation $reservationId for user $userId. Reason: $reason")

        } catch (e: Exception) {
            logger.error("Error cancelling reservation $reservationId: ${e.message}")
            throw ReservationCancellationException("Error: Failed to cancel reservation $reservationId")
        }
    }

    @Transactional
    override fun reassignVehicle(userId: Long, reservationId: Long, newVehicleId: Long): ReassignVehicleResponse {
        logger.info("Reassigning vehicle for reservation $reservationId, user $userId, new vehicle $newVehicleId")

        // Verifica che la prenotazione esista e appartenga all'utente
        val reservation = reservationRepository.findByIdAndUserId(reservationId, userId)
            ?: throw ReservationNotFoundException("Error: Reservation with id $reservationId for user $userId not found")

        // Verifica che la prenotazione non sia già completata
        if (reservation.releaseDate != null) {
            throw ReservationAlreadyCompletedException("Error: Reservation with id $reservationId is already completed and cannot be reassigned")
        }

        // Se la prenotazione è già iniziata non posso cambiare macchina
        if (reservation.startDate.isBefore(LocalDate.now())) {
            throw ReservationCancellationException("Error: Reservation with id $reservationId is already started and cannot be reassigned")
        }

        // Verifica che il nuovo veicolo esista
        val newVehicle = vehicleRepository.findVehicleById(newVehicleId)
            ?: throw VehicleNotFoundException("Error: Vehicle with id $newVehicleId not found")

        // Verifica che il nuovo veicolo sia disponibile
        if (vehicleServiceImpl.getVehicleAvailabilityStatus(newVehicle.id).toString() != Availability.AVAILABLE.toString()) {
            throw VehicleNotAvailableException("Error: Vehicle with id $newVehicleId is not available")
        }

        // Verifica che il nuovo veicolo sia diverso da quello attuale
        if (reservation.vehicle.id == newVehicleId) {
            throw SameVehicleException("Error: The new vehicle is the same as the current one")
        }

        // Verifica che il nuovo veicolo sia disponibile nel periodo della prenotazione
        val hasOverlappingReservations = reservationRepository.findOverlappingReservations(
            newVehicleId,
            reservation.startDate,
            reservation.scheduledEndDate,
            reservationId // Esclude la prenotazione corrente
        )

        if (hasOverlappingReservations) {
            throw OverlapDateReservationException("Error: The new vehicle is not available for the reservation period")
        }

        // Verifica il punteggio minimo dell'utente per il nuovo veicolo
        val userResponse = userServiceClient.getUserById(userId)
            ?: throw UserNotFoundException("User Not Found")

        if (userResponse.reliabilityScore < newVehicle.minimumScore) {
            throw ReliabilityScoreTooLowException("Error: User reliability score is too low for the new vehicle")
        }

        // Salva il vecchio veicolo per la risposta
        val oldVehicle = reservation.vehicle

        // Aggiorna la prenotazione con il nuovo veicolo
        reservation.vehicle = newVehicle

        reservation.reassignmentRequired = false

        val updatedReservation = reservationRepository.save(reservation)

        // Invio email di modifica veicolo
        val emailDetails = EmailDetails(
            recipient = userResponse.mail, // Assumendo che l'oggetto user abbia un campo email
            subject = "Vehicle Updated - ID: $reservationId",
            msgBody = Utils.buildReassignmentEmailBody(updatedReservation, oldVehicle, newVehicle)
        )

        val emailResult = emailService.sendSimpleMail(emailDetails)
        logger.info("Email reassignment notification sent to user $userId: $emailResult")

        logger.info("Successfully reassigned vehicle for reservation $reservationId from vehicle ${oldVehicle.id} to vehicle $newVehicleId")

        return ReassignVehicleResponse(
            message = "Vehicle reassigned successfully",
            oldVehicleId = oldVehicle.id,
            newVehicleId = newVehicleId,
            reservationId = reservationId
        )
    }
    @Transactional
    override fun confirmPickup(userId: Long, reservationId: Long) {
        logger.info("Confirming pickup for reservation $reservationId, user $userId")

        val reservation = reservationRepository.findByIdAndUserId(reservationId, userId)
            ?: throw ReservationNotFoundException("Error: Reservation with id $reservationId for user $userId not found")

        // Verifica che la prenotazione non sia già stata ritirata
        if (reservation.status === ReservationStatus.CONFIRMED) {
            throw ReservationAlreadyPickedUpException("Error: Reservation $reservationId already picked up")
        }

        // Verifica che la prenotazione non sia scaduta o cancellata
        if (reservation.status === ReservationStatus.AUTO_CANCELED || reservation.status === ReservationStatus.CANCELED) {
            throw ReservationCancellationException("Error: Reservation $reservationId was auto-cancelled")
        }

        reservation.status = ReservationStatus.CONFIRMED //in questo modo possiamo vedere anche le reservation in corso

        reservationRepository.save(reservation)

        logger.info("Pickup confirmed for reservation $reservationId at ${LocalDateTime.now()}")
    }

    override fun getAnalytics(): AnalyticsDTO {
        logger.info("Retrieving analytics data")

        val all: List<PastReservationModel> = pastReservationRepository.findAll()
        if (all.isEmpty()) {
            return AnalyticsDTO(
                mostFrequentPickupCity = null,
                mostFrequentDropoffCity = null,
                averagePlannedDurationDays = 0.0,
                completedCount = 0,
                pendingCount = 0,
                canceledCount = 0,
                mostFrequentRoute = null,
                bestRatedVehicles = emptyList(),
                worstRatedVehicles = emptyList()
            )
        }

        // Frequenze pickup / dropoff
        val pickupCity = all.groupingBy { it.pickupAddress.trim() }.eachCount()
            .maxByOrNull { it.value }?.key

        val dropoffCity = all.groupingBy { it.pickoffAddress.trim() }.eachCount()
            .maxByOrNull { it.value }?.key

        // Durata media pianificata (giorni)
        val avgPlannedDays: Double = all
            .map { ChronoUnit.DAYS.between(it.startDate, it.scheduledEndDate).toDouble() }
            .let { list -> if (list.isEmpty()) 0.0 else list.average() }

        // Conteggi per stato (sui "past")
        val completed = all.count { it.status == ReservationStatus.COMPLETED }.toLong()
        val pending   = all.count { it.status == ReservationStatus.PENDING }.toLong()
        val canceled  = all.count { it.status == ReservationStatus.CANCELED }.toLong()
        // NB: nei tuoi sample c'è anche "DELETED". Se vuoi contarlo:
        // val deleted = all.count { it.status == ReservationStatus.DELETED }.toLong()

        // Tratta più frequente
        val route = all.groupingBy { it.pickupAddress.trim() to it.pickoffAddress.trim() }
            .eachCount()
            .maxByOrNull { it.value }
            ?.let { (pair, cnt) -> RouteStat(pair.first, pair.second, cnt.toLong()) }

        // Migliori/peggiori veicoli (solo valutazioni > 0 e COMPLETED)
        val ratedCompleted = all.filter { it.vehicleEvaluation > 0 && it.status == ReservationStatus.COMPLETED && it.vehicle != null }

        val ratingsByVehicle = ratedCompleted
            .groupBy { it.vehicle!!.id }
            .map { (vehId, list) ->
                val avg = list.map { it.vehicleEvaluation }.average()
                val veh = list.first().vehicle!!                 // stesso veicolo per tutto il gruppo
                val lp  = veh.licensePlate
                val modelStr = veh.carModel.let { cm ->
                    listOfNotNull(cm.brand, cm.model).joinToString(" ")
                } // "Brand Model", oppure null se mancante

                VehicleRating(
                    vehicleId     = vehId,
                    licensePlate  = lp,
                    averageScore  = avg,
                    ratingsCount  = list.size.toLong(),
                    carModel      = modelStr
                )
            }

        val best = ratingsByVehicle.sortedByDescending { it.averageScore }.take(
            3) // top 5
        val worst = ratingsByVehicle.sortedBy { it.averageScore }.take(3) // bottom 5

        return AnalyticsDTO(
            mostFrequentPickupCity = pickupCity,
            mostFrequentDropoffCity = dropoffCity,
            averagePlannedDurationDays = round2(avgPlannedDays),
            completedCount = completed,
            pendingCount = pending,
            canceledCount = canceled,
            mostFrequentRoute = route,
            bestRatedVehicles = best,
            worstRatedVehicles = worst
        )
    }

    private fun round2(x: Double) = round(x * 100.0) / 100.0


    @Transactional(readOnly = true)
    override fun getVehicleAnalytics(vehicleId: Long): VehicleAnalyticsDTO {
        logger.info("Building vehicle analytics for vehicleId={}", vehicleId)

        val vehicle: Vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow { IllegalArgumentException("Vehicle $vehicleId not found") }

        // ------------ Prenotazioni & Rating ------------
        val totalReservations = pastReservationRepository.countByVehicle_Id(vehicleId)
        val completed = pastReservationRepository.countByVehicle_IdAndStatus(vehicleId, ReservationStatus.COMPLETED)
        val canceled  = pastReservationRepository.countByVehicle_IdAndStatus(vehicleId, ReservationStatus.CANCELED)
        val deleted   = pastReservationRepository.countByVehicle_IdAndStatus(vehicleId, ReservationStatus.DELETED)

        val avgEvalRaw = pastReservationRepository.averageEvaluation(vehicleId) // Double? (solo >0)
        val avgEval = avgEvalRaw?.let { round2(it) }

        val rated = pastReservationRepository.findRatedByVehicleOrderByDeliveredDesc(vehicleId) // solo eval >0
        val ratingsCount = rated.size.toLong()
        val lastEval = rated.firstOrNull()?.let {
            LastEvaluationDTO(
                deliveredAt = it.deliveredDate,
                score = it.vehicleEvaluation,
                description = it.evaluationDescription.takeIf { s -> s.isNotBlank() }
            )
        }
        val meetsMin = avgEval?.let { it >= vehicle.minimumScore } ?: false

        // ------------ Durata pianificata media ------------
        val durations = pastReservationRepository.findByVehicle_Id(vehicleId).mapNotNull { pr ->
            val start = pr.startDate
            val end = pr.scheduledEndDate
            // protezione: se per qualche record end < start, lo scarto
            if (end != null && start != null && !end.isBefore(start)) {
                ChronoUnit.DAYS.between(start, end).toDouble()
            } else null
        }
        val avgPlanned = durations.takeIf { it.isNotEmpty() }?.average()?.let { round2(it) }

        // ------------ Rotta più frequente & ultima consegna ------------
        val topRouteRow = pastReservationRepository.topRoutes(vehicleId).firstOrNull()
        val topRoute = topRouteRow?.let {
            RouteStat(
                pickup = it[0] as String,
                dropoff = it[1] as String, // NB: in entity è pickoffAddress, la query già lo gestisce come alias
                count = (it[2] as Number).toLong()
            )
        }
        val lastDelivered: Date? = pastReservationRepository.lastDeliveredDate(vehicleId)
        val daysSinceLastDelivery: Long? = lastDelivered?.let {
            val today = LocalDate.now()
            val deliveredLocal = it.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
            ChronoUnit.DAYS.between(deliveredLocal, today)
        }

        // ------------ Manutenzioni ------------
        val pendingMaint = maintenanceService.countByVehicleIdAndStatus(vehicleId, Status.PENDING)
        val completedMaint = maintenanceService.countByVehicleIdAndStatus(vehicleId, Status.COMPLETED)
        val nextMaint = maintenanceService
            .findFirstByVehicleIdAndStatusOrderByScheduledMaintenanceDateAsc(vehicleId, Status.PENDING)
            ?.scheduledMaintenanceDate

        // ------------ Difetti ------------
        val defectsCount = pastDefectRepository.countByVehicle_Id(vehicleId)
        val lastDefect = pastDefectRepository.findFirstByVehicle_IdOrderByDefectDateDesc(vehicleId)?.let {
            LastDefectDTO(date = it.defectDate, description = it.description)
        }

        // ------------ Attive (extra) ------------
        val activeReservationsOpen = activeReservationRepository.countByVehicle_Id(vehicleId)

        val availability = vehicleServiceImpl.getVehicleAvailabilityStatus(vehicleId).toString()

        // ------------ Risposta ------------
        return VehicleAnalyticsDTO(
            vehicleId = vehicleId,
            licensePlate = vehicle.licensePlate,
            availability = availability,
            kilometersTravelled = vehicle.kilometersTravelled,
            pendingCleaning = vehicle.pendingCleaning,
            pendingRepairsFlag = vehicle.pendingRepairs,
            minimumScore = vehicle.minimumScore,

            averageEvaluation = avgEval,
            ratingsCount = ratingsCount,
            meetsMinimumScore = meetsMin,
            totalReservationsCount = totalReservations,
            completedReservationsCount = completed,
            canceledReservationsCount = canceled,
            deletedReservationsCount = deleted,

            averagePlannedDurationDays = avgPlanned,
            mostFrequentRoute = topRoute,
            lastReservationDeliveredAt = lastDelivered,
            lastEvaluation = lastEval,

            maintenancePendingCount = pendingMaint,
            maintenanceCompletedCount = completedMaint,
            nextScheduledMaintenanceDate = nextMaint,

            pastDefectsCount = defectsCount,
            lastDefect = lastDefect,

            activeReservationsOpenCount = activeReservationsOpen,
            daysSinceLastDelivery = daysSinceLastDelivery
        )
    }
}