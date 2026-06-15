package org.wa2.paymentservice.entities

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.springframework.data.annotation.CreatedDate
import org.wa2.paymentservice.utils.EpochMicrosecondsDeserializer
import org.wa2.paymentservice.utils.EpochMicrosecondsSerializer
import java.time.Instant
import java.time.LocalDateTime
import java.util.*

@MappedSuperclass
class BaseEntity {


    @JsonProperty("created_at")
    @JsonDeserialize(using = EpochMicrosecondsDeserializer::class)
    @JsonSerialize(using = EpochMicrosecondsSerializer::class)
    val createdAt: Instant? = null
}