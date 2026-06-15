package org.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated

@Validated
data class PatchElegibilityDTO(
    @field:NotNull(message = "UserId cannot be null")
    val userId: Long,

    @field:NotNull(message = "reliabilityScore cannot be null")
    val reliabilityScore: Int,

    @field:NotNull(message="num rentals cannot be null")
    val numRentals:Long

    )