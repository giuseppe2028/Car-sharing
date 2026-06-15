package org.wa2.analyticsservice.streams

import org.apache.kafka.common.serialization.Serdes
import org.apache.kafka.streams.StreamsBuilder
import org.apache.kafka.streams.kstream.Consumed
import org.apache.kafka.streams.kstream.KStream
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.support.serializer.JsonSerde
import org.wa2.analyticsservice.events.MaintenanceEvent
import org.wa2.analyticsservice.events.PaymentEvent
import org.wa2.analyticsservice.events.ReservationEvent

import org.wa2.analyticsservice.events.VehicleEvent

@Configuration
class TopologySources {

    private val RES_PAST = "reservations.public.past_reservations"
    private val MAINT = "reservations.public.maintenance"
    private val TOPIC_VEHICLES = "reservations.public.vehicles"
    private val TOPIC_PAYMENTS = "reservations.public.payments"

    @Bean("reservationsStream")
    fun reservationsStream(builder: StreamsBuilder): KStream<String, ReservationEvent> =
        builder.stream(
            RES_PAST,
            Consumed.with(
                Serdes.String(),
                JsonSerde(ReservationEvent::class.java).apply { deserializer().ignoreTypeHeaders() })
        )

    @Bean("maintenancesStream")
    fun maintStream(builder: StreamsBuilder): KStream<String, MaintenanceEvent> =
        builder.stream(
            MAINT,
            Consumed.with(
                Serdes.String(),
                JsonSerde(MaintenanceEvent::class.java).apply { deserializer().ignoreTypeHeaders() })
        )
}
/*    @Bean("vehiclesStream")
    fun vehicleStream(builder: StreamsBuilder): KStream<String, VehicleEvent> =
        builder.stream(
            TOPIC_VEHICLES,
            Consumed.with(Serdes.String(), JsonSerde(VehicleEvent::class.java).apply { deserializer().ignoreTypeHeaders() })
        )*/

/*    @Bean("paymentStream")
    fun paymentStream(builder: StreamsBuilder): KStream<String, PaymentEvent> =
        builder.stream(
            TOPIC_PAYMENTS,
            Consumed.with(Serdes.String(), JsonSerde(PaymentEvent::class.java).apply { deserializer().ignoreTypeHeaders() })
        )*/
