package org.wa2.reservationservice.controllers

import jakarta.validation.ConstraintViolationException
import org.springframework.http.*
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import org.wa2.reservationservice.exceptions.*
import java.net.URI


@RestControllerAdvice
class ControllerAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(LimitPageNotValidException::class)
    fun limitPageNotValidException(exception: LimitPageNotValidException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "Limit and Page Not Valid"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(CarModelNotFoundException::class)
    fun carModelNotFoundException(exception: CarModelNotFoundException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
        title = "Car Model Not Found"
        detail = exception.message
        type = URI("/car-model/exception")
    }

    @ExceptionHandler(DuplicateCarModelException::class)
    fun duplicateCarModelException(exception: DuplicateCarModelException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
        title = "Duplicate Car Model"
        detail = exception.message
        type = URI("/car-model/exception")
    }

    @ExceptionHandler(UserNotAuthorizedException::class)
    fun userNotAuthorizedException(exception: UserNotAuthorizedException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
        title = "User Not Authorized"
        detail = exception.message
        type = URI("/user/exception")
    }

    @ExceptionHandler(VehicleNotFoundException::class)
    fun vehicleNotFoundException(exception: VehicleNotFoundException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
        title = "Vehicle Not Found"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(DuplicateVehicleException::class)
    fun duplicateVehicleException(exception: DuplicateVehicleException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
        title = "Duplicate Vehicle"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun constraintViolationException(exception: ConstraintViolationException):ProblemDetail {
        val errors:MutableMap<String,String> = mutableMapOf()
        exception.constraintViolations.forEach{
                constraintViolation -> errors[constraintViolation.propertyPath.toString()] = constraintViolation.message
        }
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Validation Error"
            detail = errors.values.toString()
            type = URI("/car-model/exception.message")
        }
    }

    @ExceptionHandler(MaintenanceRecordNotFoundException::class)
    fun maintenanceRecordNotFoundException(exception: MaintenanceRecordNotFoundException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Maintenance Record Not Found"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(DuplicateMaintenanceRecordException::class)
    fun duplicateMaintenanceRecordException(exception: DuplicateMaintenanceRecordException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
        title = "Maintenance Record already exists"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(MismatchBetweenVehicleIdAndMaintenanceRecordId::class)
    fun mismatchBetweenVehicleIdAndMaintenanceRecordId(exception: MismatchBetweenVehicleIdAndMaintenanceRecordId):ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Mismatch between vehicle id and maintenance record id"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(NoteNotFoundException::class)
    fun noteNotFoundException(exception: NoteNotFoundException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Note Not Found"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(DuplicateNoteException::class)
    fun duplicateVehicleException(exception: DuplicateNoteException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
        title = "Maintain Record Not Found"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(SortNotValidException::class)
    fun sortNotValidException(exception: SortNotValidException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "Error in sorting the elements"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(ForbiddenResourceVehicleException::class)
    fun forbiddenResourceVehicleException(exception: ForbiddenResourceVehicleException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "You are not allowed to edit some fields of this resource"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    override fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        val body = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST)
        body.detail = "Malformed JSON request"
        return ResponseEntity(body, headers, status)
    }


    @ExceptionHandler(ValueOutOfRangeException::class)
    fun valueOutOfRangeException(exception: ValueOutOfRangeException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "value out of range exception"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(ErrorDateException::class)
    fun errorDateException(exception: ErrorDateException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "Error in date, scheduled date is before than request date or end date is before of scheduled date"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(MismatchVehicleException::class)
    fun mismatchVehicleException(exception: MismatchVehicleException):ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
        title = "Id vehicle in the url doesn't match id vehicle in the body"
        detail = exception.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(WebClientException::class)
    fun handleWebClientError(ex: WebClientException): ProblemDetail {
        return ProblemDetail.forStatus(ex.statusCode).apply{
            title = "Error with services"
            detail = ex.responseBodyAsString
            type = URI("/vehicle/exception")
        }

    }

    @ExceptionHandler(OverlapDateReservationException::class)
    fun overlapDateReservationException(ex: OverlapDateReservationException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply{
            title = "Date overlap exception"
            detail = ex.message
            type = URI("/vehicle/exception")
        }

    @ExceptionHandler(ReliabilityScoreTooLowException::class)
    fun reliabilityScoreTooLowException(ex: ReliabilityScoreTooLowException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.FORBIDDEN).apply{
        title = "User not permitted to request the reservation"
        detail = ex.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(UserNotFoundException::class)
    fun userNotFoundException(ex: UserNotFoundException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "User not found"
        detail = ex.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(VehicleHasActiveReservationException::class)
    fun vehicleHasActiveReservationException(ex: VehicleHasActiveReservationException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.FORBIDDEN).apply{
        title = "Vehicle can not be deleted: it has active reservation"
        detail = ex.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(ReservationNotFoundException::class)
    fun reservationNotFoundException(ex: ReservationNotFoundException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Reservation not found"
        detail = ex.message
        type = URI("/vehicle/exception")
    }

    @ExceptionHandler(PaymentServiceException::class)
    fun paymentServiceException(ex: PaymentServiceException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "Payment failed"
        detail = ex.message
        type = URI("/reservation/payment/exception")
    }

    @ExceptionHandler(NoAvailableVehicleException::class)
    fun noAvailableVehicleException(ex: NoAvailableVehicleException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Vehicle available for reservation not found"
        detail = ex.message
        type = URI("/vehicle/exception")
    }

}


