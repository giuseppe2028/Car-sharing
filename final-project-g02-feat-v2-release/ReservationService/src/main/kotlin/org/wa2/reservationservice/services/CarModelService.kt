package org.wa2.reservationservice.services

import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.wa2.reservationservice.dtos.AllCarModelDTO
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.enums.CarModelSortField

interface CarModelService {
    fun getAllCarModels(
        limit: Int,
        page: Int,
        model: String?,
        year: Int?,
        brand: String?,
        engineType: String?,
        segment: String?,
        seatingCapacity: Int?,
        startingPrice: Double?,
        endPrice: Double?,
        trasmission: String?,
        sort: CarModelSortField?,
        order: String?,
        startAvailabilityDate: String?,
        endAvailabilityDate: String?,
        username: String?
    ): Page<AllCarModelDTO>
    fun getCarModel(carModelId: Long): CarModelDTO
    fun insertCarModel(@Valid carModel: CarModelDTO): CarModelDTO
    fun modifyCarModel(carModelId: Long, @Valid carModel: CarModelDTO): CarModelDTO
    fun deleteCarModel(carModelId: Long)
}
