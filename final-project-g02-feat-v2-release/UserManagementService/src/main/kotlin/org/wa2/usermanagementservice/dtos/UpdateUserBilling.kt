package org.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull

data class UpdateUserBilling (

    @field:NotNull(message = "Billing address cannot be null")
    @field:NotEmpty(message = "Billing address cannot be empty")
    var billingAddress: String,

    @field:NotNull(message = "Country cannot be null")
    @field:NotEmpty(message = "Country cannot be empty")
    var country: String,

    @field:NotEmpty(message = "Zip code cannot be empty")
    @field:NotNull(message = "Zip code cannot be null")
    var zipCode: String,
)