package org.wa2.analyticsservice.events

import com.fasterxml.jackson.annotation.JsonAlias
import com.fasterxml.jackson.annotation.JsonProperty

data class ReservationEvent(
    val id: Long?,
    val createdAt: Long?,
    val startDate: Array<Int>,
    val licensePlate:String,
    val carModel:String,
    val scheduledEndDate: Array<Int>,
    val deliveredDate: Array<Int>,
    val userId: Long?,
    val pickupAddress: String?,
    val dropoffAddress: String?,
    val vehicleId: Long?,
    @JsonProperty("evaluationScore")
    val vehicleEvaluation: Int,
    val status: String,
    val evaluationDescription: String?,
    val event:String,
    val aggKey:String,
    @JsonProperty("kilometersTravelled")
    val kilometersDriven:Double
)
