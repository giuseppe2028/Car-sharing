package org.wa2.reservationservice.utils

import org.wa2.reservationservice.entities.MaintenanceRecord
import org.wa2.reservationservice.enums.Status
import java.util.Date

object MaintenanceUtils {

    /**
     * Calcola dinamicamente lo stato di una manutenzione in base alle date.
     * - Se la data corrente è prima della data di inizio → PENDING
     * - Se è compresa tra inizio e fine (inclusi) → ONGOING
     * - Se è dopo la data di fine → COMPLETED
     */
    fun calculateStatus(maintenance: MaintenanceRecord): Status {
        val now = Date()
        val start = maintenance.scheduledMaintenanceDate
        val end = maintenance.endMaintenanceDate

        return when {
            now.before(start) -> Status.PENDING
            !now.after(end) -> Status.ONGOING
            else -> Status.COMPLETED
        }
    }
}