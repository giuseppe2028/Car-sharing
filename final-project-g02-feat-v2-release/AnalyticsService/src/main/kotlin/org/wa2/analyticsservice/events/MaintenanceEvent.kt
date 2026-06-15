package org.wa2.analyticsservice.events

/*
data class MaintenanceEvent(
    val id: String,
    val vehicle_id: String,              // es. "MaintenanceUpserted"
    val request_date: Long,              // ISO-8601
    val end_date: Long,
    val description: String,
    val status: String, // PENDING | COMPLETED | ...
    val scheduled_maintenance_date: String? = null
)
*/

data class MaintenanceEvent(
    val id: String,
    val event: String,              // es. "MaintenanceUpserted"
    val vehicle_id: String,              // es. "MaintenanceUpserted"
    val request_date: Long?,              // ISO-8601
    val end_date: Long?,
    val description: String?,
    val status: String?, // PENDING | COMPLETED | ...
    val scheduled_maintenance_date: String? = null
)
