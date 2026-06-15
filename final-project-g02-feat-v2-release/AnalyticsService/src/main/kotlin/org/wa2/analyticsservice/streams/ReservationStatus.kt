package org.wa2.analyticsservice.streams

import org.apache.kafka.common.serialization.Serdes
import org.apache.kafka.common.utils.Bytes
import org.apache.kafka.streams.KeyValue
import org.apache.kafka.streams.kstream.*
import org.apache.kafka.streams.state.KeyValueStore
import org.apache.kafka.streams.state.QueryableStoreTypes
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.kafka.annotation.EnableKafkaStreams
import org.springframework.kafka.support.serializer.JsonSerde
import org.springframework.stereotype.Component
import org.wa2.analyticsservice.events.MaintenanceEvent
import org.wa2.analyticsservice.events.ReservationEvent
import org.wa2.analyticsservice.model.GlobalAnalytics
import org.wa2.analyticsservice.utils.fromArrayToDate
import org.wa2.analyticsservice.utils.fromLongToDate
import java.time.temporal.ChronoUnit


data class CityCount(val city: String, val count: Long)
data class DurationStats(val sum: Long = 0, val count: Long = 0) {
    val average: Double
        get() = if (count == 0L) 0.0 else sum.toDouble() / count
}

@Component
class ReservationStatus {

    private val log: Logger = LoggerFactory.getLogger(ReservationStatus::class.java)

    @Bean
    fun process(
        @Qualifier("reservationsStream") reservations: KStream<String, ReservationEvent>,
        @Qualifier("maintenancesStream") maints: KStream<String, MaintenanceEvent>
    ): KStream<String, ReservationEvent> {

        val reservationSerde = JsonSerde(ReservationEvent::class.java).apply { deserializer().ignoreTypeHeaders() }
        val maintenanceSerde = JsonSerde(MaintenanceEvent::class.java).apply { deserializer().ignoreTypeHeaders() }
        val cityCountSerde = JsonSerde(CityCount::class.java)
        val durationSerde = JsonSerde(DurationStats::class.java)

        log.info("Starting ReservationStatus stream processing...")

        // Log di debug in ingresso
        maints.peek { key, value -> log.info("Analytics from maints -> key={}, value={}", key, value) }
        reservations.peek { key, value -> log.info("Received event -> key={}, value={}", key, value) }

        val maintenanceCountsByStatus: KTable<String, Long> = maints
            .groupBy({ _, v -> v.status?.uppercase() }, Grouped.with(Serdes.String(), maintenanceSerde))
            .count(
                Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("maintenances-by-status")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Long())
            )

        val reservationCountsByStatus: KTable<String, Long> = reservations
            .groupBy({ _, v -> v.status.uppercase() }, Grouped.with(Serdes.String(), reservationSerde))
            .count(
                Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("reservations-by-status")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Long())
            )

        val pickupCityCounts: KTable<String, Long> = reservations
            .filterNot { _, v -> v.status.uppercase() == "DELETED" }
            .groupBy({ _, e -> e.pickupAddress }, Grouped.with(Serdes.String(), reservationSerde))
            .count(
                Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("pickup-city-counts")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Long())
            )

        val dropoffCityCounts: KTable<String, Long> = reservations
            .filterNot { _, v -> v.status.uppercase() == "DELETED" }
            .groupBy({ _, e -> e.dropoffAddress }, Grouped.with(Serdes.String(), reservationSerde))
            .count(
                Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("dropoff-city-counts")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Long())
            )

        // Max globali
        val globalMaxPickupCity = maxCityAggregator(pickupCityCounts, cityCountSerde, "global-max-pickup-city")
        val globalMaxDropOffCity = maxCityAggregator(dropoffCityCounts, cityCountSerde, "global-max-dropoff-city")

        // Most frequented route
        val routeCounts: KTable<String, Long> = reservations
            .filterNot { _, v -> v.status.uppercase() == "DELETED" }
            .groupBy({ _, r -> "${r.pickupAddress}|${r.dropoffAddress}" }, Grouped.with(Serdes.String(), reservationSerde))
            .count(
                Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("route-counts")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Long())
            )

        val globalMaxRoute: KTable<String, CityCount> = routeCounts
            .toStream()
            .map { route, count ->
                val (pickup, dropoff) = route.split("|")
                KeyValue("GLOBAL", CityCount("$pickup -> $dropoff", count))
            }
            .groupByKey(Grouped.with(Serdes.String(), cityCountSerde))
            .reduce(
                { a, b -> if (b.count >= a.count) b else a },
                Materialized.`as`<String, CityCount, KeyValueStore<Bytes, ByteArray>>("global-max-route")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(cityCountSerde)
            )

        // Best evaluation
        val bestEvaluation: KTable<String, ReservationEvent> = reservations
            .filterNot { _, v -> v.status.uppercase() == "DELETED" }
            .map { _, r -> KeyValue("GLOBAL", r) }
            .groupByKey(Grouped.with(Serdes.String(), reservationSerde))
            .reduce(
                { a, b -> if (b.vehicleEvaluation >= a.vehicleEvaluation) b else a },
                Materialized.`as`<String, ReservationEvent, KeyValueStore<Bytes, ByteArray>>("best-eval")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(reservationSerde)
            )

        // Worst evaluation
        val worstEvaluation: KTable<String, ReservationEvent> = reservations
            .filterNot { _, v -> v.status.uppercase() == "DELETED" }
            .map { _, r -> KeyValue("GLOBAL", r) }
            .groupByKey(Grouped.with(Serdes.String(), reservationSerde))
            .reduce(
                { a, b -> if (b.vehicleEvaluation <= a.vehicleEvaluation) b else a },
                Materialized.`as`<String, ReservationEvent, KeyValueStore<Bytes, ByteArray>>("worst-eval")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(reservationSerde)
            )

        // Duration Average
        val reservationsWithDuration: KStream<String, Long> = reservations.map { _, r ->
            val pickup = fromArrayToDate(r.startDate)
            val dropoff = fromArrayToDate(r.deliveredDate)
            val durationDays = maxOf(0, ChronoUnit.DAYS.between(pickup, dropoff))
            log.info("Duration calc -> ${r.id}: $pickup to $dropoff = $durationDays days")
            KeyValue(r.id.toString(), durationDays)
        }

        val durationStats: KTable<String, DurationStats> = reservationsWithDuration
            .map { _, duration -> KeyValue("GLOBAL", duration) }
            .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
            .aggregate(
                { DurationStats(0, 0) },
                { _, duration, agg -> DurationStats(agg.sum + duration, agg.count + 1) },
                Materialized.`as`<String, DurationStats, KeyValueStore<Bytes, ByteArray>>("duration-stats")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(durationSerde)
            )

        // Joins su GlobalAgg
        var agg: KTable<String, GlobalAgg> = globalMaxPickupCity.mapValues { v -> GlobalAgg(maxPickupCity = v) }
        agg = agg.join(globalMaxDropOffCity) { a, v -> a.copy(maxDropoffCity = v) }
        agg = agg.join(globalMaxRoute) { a, v -> a.copy(maxRoute = v) }
        agg = agg.join(durationStats) { a, v -> a.copy(avgDuration = v.average) }
        agg = agg.join(bestEvaluation) { a, v -> a.copy(bestEval = v) }
        agg = agg.join(worstEvaluation) { a, v -> a.copy(worstEval = v) }

        val dtoTable: KTable<String, GlobalAnalytics> = agg
            .mapValues { a ->
                GlobalAnalytics(
                    maxPickupCity = a.maxPickupCity,
                    maxDropoffCity = a.maxDropoffCity,
                    maxRoute = a.maxRoute,
                    avgDuration = a.avgDuration,
                    bestEval = a.bestEval,
                    worstEval = a.worstEval
                )
            }
            .toStream()
            .map { _, v -> KeyValue("GLOBAL", v) } // <-- re-key globale
            .groupByKey(Grouped.with(Serdes.String(), JsonSerde(GlobalAnalytics::class.java)))
            .reduce(
                { _, newV -> newV }, // tiene sempre l'ultimo snapshot globale
                Materialized.`as`<String, GlobalAnalytics, KeyValueStore<Bytes, ByteArray>>("global-analytics-store")
                    .withKeySerde(Serdes.String())
                    .withValueSerde(JsonSerde(GlobalAnalytics::class.java))
            )



        dtoTable.toStream()
            .peek { _, v -> log.info("Publishing GlobalAnalytics snapshot: $v") }
            .to("global-analytics", Produced.with(Serdes.String(), JsonSerde(GlobalAnalytics::class.java)))

        return reservations
    }

    private fun maxCityAggregator(
        cityCounts: KTable<String, Long>,
        cityCountSerde: JsonSerde<CityCount>,
        storeName: String
    ): KTable<String, CityCount> {
        return cityCounts
            .toStream()
            .map { city, cnt -> KeyValue("GLOBAL", CityCount(city, cnt)) }
            .groupByKey(Grouped.with(Serdes.String(), cityCountSerde))
            .reduce(
                { a, b -> if (b.count >= a.count) b else a },
                Materialized.`as`<String, CityCount, KeyValueStore<Bytes, ByteArray>>(storeName)
                    .withKeySerde(Serdes.String())
                    .withValueSerde(cityCountSerde)
            )
    }
}

private data class GlobalAgg(
    val maxPickupCity: CityCount? = null,
    val maxDropoffCity: CityCount? = null,
    val maxRoute: CityCount? = null,
    val avgDuration: Double? = null,
    val bestEval: ReservationEvent? = null,
    val worstEval: ReservationEvent? = null
)
