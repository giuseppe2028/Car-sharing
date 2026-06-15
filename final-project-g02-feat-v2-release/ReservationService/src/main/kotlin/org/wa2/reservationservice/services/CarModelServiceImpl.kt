package org.wa2.reservationservice.services

import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.enums.CarModelSortField
import org.wa2.reservationservice.exceptions.CarModelNotFoundException
import org.wa2.reservationservice.exceptions.DuplicateCarModelException
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.SortNotValidException
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.utils.CarModelSpecification
import java.time.LocalDate
import kotlin.math.log

@Service
@Validated
class CarModelServiceImpl(
    private val carModelRepository: CarModelRepository,
    private val userServiceClient: UserServiceClientAdapter
) :CarModelService {

    private val logger = LoggerFactory.getLogger(CarModelServiceImpl::class.java)

    override fun getAllCarModels(
        limit:Int,
        page:Int,
        model: String?,
        year: Int?,
        brand: String?,
        engineType:String?,
        segment:String?,
        seatingCapacity:Int?,
        startingPrice:Double?,
        endPrice:Double?,
        trasmission:String?,
        sort: CarModelSortField?,
        order:String?,
        startAvailabilityDate: String?,
        endAvailabilityDate: String?,
        username:String?
    ): Page<AllCarModelDTO> {

        if(limit < 0 || page < 0) throw LimitPageNotValidException("Limit or page must be greater than zero")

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

        var spec: Specification<CarModel?>? = null

        if (!model.isNullOrBlank()) {
            spec = Specification.where(CarModelSpecification.hasModel(model))
        }

        if (year != null) {
            //if spec is null make a where, or if is not null make simply a and
            spec = (spec?.and(CarModelSpecification.hasYear(year))) ?: Specification.where(CarModelSpecification.hasYear(year))
        }

        if (!brand.isNullOrBlank()) {
            spec = (spec?.and(CarModelSpecification.hasBrand(brand))) ?: Specification.where(CarModelSpecification.hasBrand(brand))
        }

        if (!engineType.isNullOrBlank()) {
            spec = (spec?.and(CarModelSpecification.hasEngineType(engineType))) ?: Specification.where(CarModelSpecification.hasEngineType(engineType))
        }

        if (!segment.isNullOrBlank()) {
            spec = (spec?.and(CarModelSpecification.hasSegment(segment))) ?: Specification.where(CarModelSpecification.hasSegment(segment))
        }

        if (seatingCapacity != null) {
            spec = (spec?.and(CarModelSpecification.hasSeatingCapacity(seatingCapacity))) ?: Specification.where(CarModelSpecification.hasSeatingCapacity(seatingCapacity))
        }

        if (!trasmission.isNullOrBlank()) {
            spec = (spec?.and(CarModelSpecification.hasTransmission(trasmission))) ?: Specification.where(CarModelSpecification.hasTransmission(trasmission))
        }

        if (startingPrice != null || endPrice != null) {

            spec = (spec?.and(CarModelSpecification.priceRange(startingPrice, endPrice))) ?: Specification.where(CarModelSpecification.priceRange(startingPrice, endPrice))
        }


        if (username != null) {
            val user = userServiceClient.getUserByUsername(username);
            val userScore = user?.reliabilityScore;
            if(userScore != null && user.role == "CUSTOMER"){
                logger.info("Retrieved reliability score $userScore for user $username")
                val scoreSpec = Specification<CarModel?> { root, query, cb ->
                    if (query == null) return@Specification null

                    val vehicleSubquery = query.subquery(Long::class.java)
                    val vehicleRoot = vehicleSubquery.from(Vehicle::class.java)
                    vehicleSubquery.select(vehicleRoot.get<Long>("id"))
                    vehicleSubquery.where(
                        cb.equal(vehicleRoot.get<Any>("carModel"), root),
                        cb.lessThanOrEqualTo(vehicleRoot.get<Int>("minimumScore"), userScore)
                    )

                    cb.exists(vehicleSubquery)
                }
                spec = spec?.and(scoreSpec) ?: scoreSpec
            }
            else logger.info("No reliability score found for user $username")
        }


        // Aggiungi la nuova specification per la disponibilità
        if (!startAvailabilityDate.isNullOrBlank() && !endAvailabilityDate.isNullOrBlank()) {

            val start = LocalDate.parse(startAvailabilityDate)
            val end = LocalDate.parse(endAvailabilityDate)

            if (end.isBefore(start)) {
                throw IllegalArgumentException("End date must be after start date")
            }
            if (username != null) {
                val user = userServiceClient.getUserByUsername(username);
                if (user != null) {
                    if (user.role == "CUSTOMER") {
                        spec = (spec?.and(
                            CarModelSpecification.hasAvailableVehicleInDateRange(
                                startAvailabilityDate,
                                endAvailabilityDate
                            )
                        )) ?: Specification.where(
                            CarModelSpecification.hasAvailableVehicleInDateRange(
                                startAvailabilityDate,
                                endAvailabilityDate
                            )
                        )
                    }
                }
            }
        }

        return carModelRepository.findAll(spec ?: Specification.where(null), pageable)
            .map { it.toAllCarModelDTO() }
    }

    override fun getCarModel(carModelId: Long): CarModelDTO {
        return carModelRepository.findCarModelById(carModelId)?.toDTO() ?: throw CarModelNotFoundException("Error: car Model with id $carModelId Not Found")
    }

    override fun insertCarModel(carModel: CarModelDTO):CarModelDTO {
        if(carModelRepository.existsCarModelByModelAndBrand(carModel.model,carModel.brand)) throw DuplicateCarModelException("Error: car with brand ${carModel.brand} and model ${carModel.model} already exists")
        val result = carModelRepository.save(carModel.copy(id=0L).toEntity()).toDTO()
        logger.info("Insert new car model with values: $result")
        return result
    }

    override fun modifyCarModel(carModelId: Long,carModel: CarModelDTO):CarModelDTO {

        if (carModelId != carModel.id) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "ID mismatch between path and body")
        if(!carModelRepository.existsById(carModelId)) throw CarModelNotFoundException("Error: car model with id ${carModel.id} not found")

        val result = (carModelRepository.save(carModel.copy(id=carModel.id).toEntity())).toDTO()
        logger.info("Modify the car model: $result")

        return result
    }
    @Transactional
    override fun deleteCarModel(carModelId: Long) {
        if(!carModelRepository.existsById(carModelId)) throw CarModelNotFoundException("Error: car model with id $carModelId not found")
        carModelRepository.deleteCarModelById(carModelId)
        logger.info("The car model with id $carModelId was deleted")
    }

}
