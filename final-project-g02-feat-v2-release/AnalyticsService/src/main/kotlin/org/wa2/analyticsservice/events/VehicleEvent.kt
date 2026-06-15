package org.wa2.analyticsservice.events

data class VehicleEvent(
    val id: Long,
    val licensePlate: String,
    val availability: String,
    val kilometersTravelled: Double,
    val pendingCleaning: Boolean,
    val pendingRepairsFlag: Boolean,
    val minimumScore: Int
)