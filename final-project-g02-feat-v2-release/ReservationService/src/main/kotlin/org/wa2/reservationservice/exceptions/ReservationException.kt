package org.wa2.reservationservice.exceptions

class ErrorDateReservationException(message: String) : Exception(message)
class OverlapDateReservationException(message: String) : Exception(message)
class ReservationNotFoundException(message: String) : Exception(message)
class PaymentServiceException(message: String) : Exception(message)
class ReservationAlreadyCompletedException(message: String) : Exception(message)
class ReservationCancellationException(message: String) : Exception(message)
class ReservationAlreadyPickedUpException(message: String) : Exception(message)
class PickupTimeoutException(message: String) : Exception(message)
class InvalidKilometesDriven(message: String) : Exception(message)