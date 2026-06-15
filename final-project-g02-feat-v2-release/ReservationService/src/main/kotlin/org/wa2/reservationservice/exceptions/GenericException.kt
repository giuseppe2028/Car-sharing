package org.wa2.reservationservice.exceptions

import org.springframework.http.HttpStatusCode
import org.springframework.web.reactive.function.client.WebClientResponseException

class LimitPageNotValidException(message:String) : Exception(message)
class UserNotAuthorizedException(message: String) : Exception(message)
class SortNotValidException(message: String) : Exception(message)
class ValueOutOfRangeException(message: String) : Exception(message)
class WebClientException(message: String,statusCode:HttpStatusCode) : WebClientResponseException(message,statusCode,"",null,null,null,null)
class UserMismatchException(message: String) : Exception(message)
class NotAllowedException(message: String) : Exception(message)
class UserNotFoundException(message: String) : Exception(message)
class NoAvailableVehicleException(message: String) : Exception(message)