package org.wa2.usermanagementservice.controllers

import jakarta.validation.ConstraintViolationException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.wa2.usermanagementservice.exceptions.DuplicateUserException
import org.wa2.usermanagementservice.exceptions.ForbiddenResourceUserException
import org.wa2.usermanagementservice.exceptions.UserNotFoundException
import java.net.URI

@RestControllerAdvice
class ControllerAdvice {

    @ExceptionHandler(UserNotFoundException::class)
    fun userNotFoundException(exception: UserNotFoundException): ProblemDetail = ProblemDetail.forStatus(
        HttpStatus.NOT_FOUND).apply{
        title = "User not found"
        detail = exception.message
        type = URI("/user/exception")
    }

    @ExceptionHandler(DuplicateUserException::class)
    fun duplicateUserException(exception: DuplicateUserException): ProblemDetail = ProblemDetail.forStatus(
        HttpStatus.CONFLICT).apply{
        title = "User already exists"
        detail = exception.message
        type = URI("/user/exception")
    }

    @ExceptionHandler(ForbiddenResourceUserException::class)
    fun forbiddenResourceUserException(exception: ForbiddenResourceUserException): ProblemDetail = ProblemDetail.forStatus(
        HttpStatus.BAD_REQUEST).apply{
        title = "Modify resource not allowed"
        detail = exception.message
        type = URI("/user/exception")
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun methodArgumentNotValidException(exception: MethodArgumentNotValidException): ProblemDetail = ProblemDetail.forStatus(
        HttpStatus.BAD_REQUEST).apply{
        title = "Arguments not valid"
        detail = exception.message
        type = URI("/user/exception")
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

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun dataIntegrityViolationException(ex: DataIntegrityViolationException): ProblemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
        title = "Data Integrity Violation"
        detail = "User with the given username or email already exists."
        type = URI("/user/exception")
    }

}