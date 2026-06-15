package org.wa2.paymentservice.utils

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import java.time.Instant
import java.util.concurrent.TimeUnit

/**
 * Deserializes epoch microseconds (as used in some database systems) to Instant
 */
class EpochMicrosecondsDeserializer : JsonDeserializer<Instant>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Instant {
        val microseconds = p.longValue
        val seconds = microseconds / 1_000_000
        val nanos = (microseconds % 1_000_000) * 1000
        return Instant.ofEpochSecond(seconds, nanos)
    }
}

/**
 * Serializes Instant to epoch microseconds (as used in some database systems)
 */
class EpochMicrosecondsSerializer : JsonSerializer<Instant>() {
    override fun serialize(value: Instant, gen: JsonGenerator, serializers: SerializerProvider) {
        val microseconds = value.epochSecond * 1_000_000 + TimeUnit.NANOSECONDS.toMicros(value.nano.toLong())
        gen.writeNumber(microseconds)
    }
}