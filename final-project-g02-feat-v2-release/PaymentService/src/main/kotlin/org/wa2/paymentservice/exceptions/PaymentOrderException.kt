package org.wa2.paymentservice.exceptions

import org.springframework.http.HttpStatus

class PaymentOrderNotFoundException(message: String) : Exception(message)
class PaymentProcessingException(message: String) : Exception(message)
class PayPalException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
class TokenNotFoundException(message: String) : Exception(message)
class PaypalAPIException(override val message: String?, val statusCode: Int) : RuntimeException(message)