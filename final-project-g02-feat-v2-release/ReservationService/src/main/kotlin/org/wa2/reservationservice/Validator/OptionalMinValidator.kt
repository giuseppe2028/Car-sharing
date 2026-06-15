package org.wa2.reservationservice.validators

import jakarta.validation.Constraint
import jakarta.validation.Payload
import org.wa2.reservationservice.Validator.OptionalMinValidatorImpl
import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [OptionalMinValidatorImpl::class])
annotation class OptionalMin(
    val value: Double,
    val message: String = "Value must be greater than {value}",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)