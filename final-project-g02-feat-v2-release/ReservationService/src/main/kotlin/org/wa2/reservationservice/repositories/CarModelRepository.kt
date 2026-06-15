package org.wa2.reservationservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.entities.CarModel

@Repository
interface CarModelRepository:JpaRepository<CarModel, Long>, JpaSpecificationExecutor<CarModel>  {
    fun findCarModelByModel(model:String):CarModel?
    fun findCarModelById(id:Long): CarModel?
    fun existsCarModelByModelAndBrand(model:String, brand:String):Boolean
    fun deleteCarModelById(id: Long)
}