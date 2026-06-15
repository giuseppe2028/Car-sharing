package org.wa2.reservationservice.validators

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class EnumValidatorImpl : ConstraintValidator<EnumValidator, Any> {
val logger: Logger = LoggerFactory.getLogger(EnumValidatorImpl::class.java)
    private lateinit var acceptedValues: List<String>

    override fun initialize(annotation: EnumValidator) {
        acceptedValues = annotation.enumClass.java.enumConstants.map { it.name }
    }

    override fun isValid(value: Any?, context: ConstraintValidatorContext): Boolean {
        if (value == null) return true
        logger.info("Value is not valid: {} {}", value.javaClass.name, acceptedValues)

        return  when(value){
            is Enum<*> ->{
                logger.info("value is compared and is enum: {} -> {}", value, acceptedValues.contains(value.name))
                acceptedValues.contains(value.name)
            }
            is String ->{
                logger.info("value is compared: {} -> {}", value, acceptedValues.contains(value))
                acceptedValues.contains(value)
            }
            else -> false
        }
    }
}