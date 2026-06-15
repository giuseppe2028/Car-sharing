package org.wa2.paymentservice.controllers

import jakarta.validation.ConstraintViolationException
import org.springframework.http.*
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import org.wa2.paymentservice.exceptions.*
import java.net.URI

@RestControllerAdvice
class ControllerAdvice: ResponseEntityExceptionHandler() {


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


    @ExceptionHandler(PaymentOrderNotFoundException::class)
    fun handlePaymentOrderNotFoundException(exception: PaymentOrderNotFoundException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Payment order not found"
        detail = exception.message
        type = URI("/orders/exception")
    }

    @ExceptionHandler(PaymentProcessingException::class)
    fun handlePaymentProcessingException(exception: PaymentProcessingException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply{
        title = "Payment processing exception"
        detail = exception.message
        type = URI("/orders/exception")
    }

    @ExceptionHandler(TokenNotFoundException::class)
    fun tokenNotFoundException(exception: TokenNotFoundException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply{
        title = "Token Not Found"
        detail = exception.message
        type = URI("/orders/exception")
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
            type = URI("/orders/exception")
        }
    }

    @ExceptionHandler(PayPalException::class)
    fun payPalException(exception: PayPalException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR).apply{
        title = "Error with paypal"
        detail = exception.message
        type = URI("/orders/exception")
    }

    @ExceptionHandler(PaypalAPIException::class)
    fun paypalAPIException(exception: PaypalAPIException): ProblemDetail = ProblemDetail.forStatus(exception.statusCode).apply{
        title = "Error with paypal"
        detail = exception.message
        type = URI("/orders/exception")
    }
}


