package org.wa2.reservationservice.exceptions

class MaintenanceRecordNotFoundException(message: String) : Exception(message)
class DuplicateMaintenanceRecordException(message: String) : Exception(message)
class MismatchBetweenVehicleIdAndMaintenanceRecordId(message: String) : Exception(message)
class ErrorDateException(message: String) : Exception(message)