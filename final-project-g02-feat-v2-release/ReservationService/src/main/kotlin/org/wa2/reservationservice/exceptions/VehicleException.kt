package org.wa2.reservationservice.exceptions

class VehicleNotFoundException(message: String) : Exception(message)
class DuplicateVehicleException(message: String) : Exception(message)
class ForbiddenResourceVehicleException(message: String) : Exception(message)
class MismatchVehicleException(message: String) : Exception(message)
class ExternalServiceException(s: String, e: Exception):Exception(s, e)
class ReliabilityScoreTooLowException(message: String) : Exception(message)
class VehicleHasActiveReservationException(message: String): Exception(message)
class VehicleNotAvailableException(message: String) : Exception(message)
class SameVehicleException(message: String) : Exception(message)