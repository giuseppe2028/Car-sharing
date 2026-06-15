package org.wa2.analyticsservice.streams

import org.apache.kafka.common.serialization.Serdes
import org.apache.kafka.common.utils.Bytes
import org.apache.kafka.streams.StreamsBuilder
import org.apache.kafka.streams.kstream.*
import org.apache.kafka.streams.state.KeyValueStore
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.stereotype.Component
import org.springframework.kafka.support.serializer.JsonSerde
import org.wa2.analyticsservice.dtos.PaymentAnalyticsDTO
import org.wa2.analyticsservice.events.PaymentEvent

@Component
class PaymentStatusTopology {

    private val log = LoggerFactory.getLogger(PaymentStatusTopology::class.java)

    @Bean
    fun paymentStats(builder: StreamsBuilder): KStream<String, PaymentEvent> {
        val paymentSerde = JsonSerde(PaymentEvent::class.java).apply {
            deserializer().ignoreTypeHeaders()
        }
        val dtoSerde = JsonSerde(PaymentAnalyticsDTO::class.java).apply {
            deserializer().ignoreTypeHeaders()
        }

        // 1) stream di eventi pagamento
        val payments: KStream<String, PaymentEvent> = builder.stream(
            "payments.analytics.status_changed",
            Consumed.with(Serdes.String(), paymentSerde)
        )

        payments.peek { k, v -> log.info("PaymentEvent in -> key={}, value={}", k, v) }

        // 2) mappo tutto su chiave "GLOBAL" per avere una singola riga aggregata
        val global: KStream<String, PaymentEvent> =
            payments.selectKey { _, v -> "GLOBAL" }

        // 3) aggregazione semplice in un PaymentAnalyticsDTO
        val table: KTable<String, PaymentAnalyticsDTO> = global
            .groupByKey(Grouped.with(Serdes.String(), paymentSerde))
            .aggregate(
                { PaymentAnalyticsDTO() },
                { _, event, acc ->
                    when (event.status.uppercase()) {
                        "CREATED" -> acc.copy(
                            totalCreated = acc.totalCreated + 1
                        )
                        "PAID" -> acc.copy(
                            totalPaid = acc.totalPaid + 1,
                            totalCreated = acc.totalCreated - 1
                        )
                        "COMPLETED" -> {
                            val newCount = acc.totalCompleted + 1
                            val newGmv = acc.gmvCompleted + event.amount
                            val avg = if (newCount > 0) newGmv / newCount else 0.0
                            acc.copy(
                                totalCompleted = newCount,
                                gmvCompleted = newGmv,
                                avgTicketCompleted = avg,
                                totalPaid = acc.totalPaid - 1
                            )
                        }
                        "CANCELLED" -> acc.copy(
                            totalCancelled = acc.totalCancelled + 1,
                            totalCreated = acc.totalCompleted - 1
                        )
                        else -> acc
                    }
                },
                Materialized.`as`<String, PaymentAnalyticsDTO, KeyValueStore<Bytes, ByteArray>>("payment-analytics-store")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(dtoSerde)
            )

        // 4) pubblico la snapshot su un topic di output (opzionale ma utile)
        table.toStream()
            .peek { k, v -> log.info("PaymentAnalyticsDTO out -> key={}, value={}", k, v) }
            .to("payment-stats", Produced.with(Serdes.String(), dtoSerde))

        return payments
    }
}
