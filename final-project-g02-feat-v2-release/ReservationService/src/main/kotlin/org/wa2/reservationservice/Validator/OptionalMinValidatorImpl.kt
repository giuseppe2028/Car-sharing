package org.wa2.reservationservice.Validator

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import org.wa2.reservationservice.validators.OptionalMin

class OptionalMinValidatorImpl : ConstraintValidator<OptionalMin, Double?> {

    private var minValue: Double = 0.0

    override fun initialize(annotation: OptionalMin) {
        minValue = annotation.value
    }

    override fun isValid(value: Double?, context: ConstraintValidatorContext): Boolean {
        return value == null || value > minValue
    }
}