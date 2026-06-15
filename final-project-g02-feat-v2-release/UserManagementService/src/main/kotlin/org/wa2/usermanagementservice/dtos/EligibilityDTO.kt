package org.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.validation.annotation.Validated

data class EligibilityDTO(

    @field:NotNull(message = "UserId cannot be null")
    val userId: Long,

    @field:NotNull(message = "reliabilityScore cannot be null")
    val reliabilityScore: Int,

    val numRentals:Long
)

