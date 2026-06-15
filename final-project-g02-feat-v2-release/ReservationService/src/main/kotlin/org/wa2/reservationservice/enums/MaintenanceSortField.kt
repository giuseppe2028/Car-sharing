package org.wa2.reservationservice.enums

enum class MaintenanceSortField(val field:String) {
    REQUESTDATE("requestMaintenanceDate"),
    ENDDATE("endMaintenanceDate"),
    SCHEDULEDMAINTENANCEDATE("scheduledMaintenanceDate"),
}