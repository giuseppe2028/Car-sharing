package org.wa2.reservationservice.utils

enum class ReservationSortField(val field:String) {
    EVALUATIONSCORE("vehicleEvaluation"),
    STARTDATE("startDate"),
    ENDDATE("scheduledEndDate"),
}