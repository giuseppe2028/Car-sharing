package org.wa2.analyticsservice.streams

import org.apache.kafka.common.serialization.Serdes
import org.apache.kafka.common.utils.Bytes
import org.apache.kafka.streams.KeyValue
import org.apache.kafka.streams.StreamsBuilder
import org.apache.kafka.streams.kstream.*
import org.apache.kafka.streams.processor.ProcessorContext
import org.apache.kafka.streams.state.KeyValueStore
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.kafka.support.serializer.JsonSerde
import org.springframework.stereotype.Component
import org.wa2.analyticsservice.dtos.*
import org.wa2.analyticsservice.events.MaintenanceEvent
import org.wa2.analyticsservice.events.ReservationEvent
import org.wa2.analyticsservice.events.VehicleEvent
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Date
import java.time.Duration
import org.apache.kafka.streams.kstream.Suppressed

private data class MaintCounts(val pending: Long = 0, val completed: Long = 0)
private data class SumCount(val sum: Double = 0.0, val count: Long = 0)
private data class VehicleAgg(
    val vehicle: VehicleEvent? = null,
    val avgEval: SumCount? = null,
    val ratingsCount: Long? = null,
    val totalCount: Long? = null,
    val completedCount: Long? = null,
    val cancelledCount: Long? = null,
    val deletedCount: Long? = null,
    val avgPlannedDays: SumCount? = null,
    val mostFreqRoute: RouteStat? = null,
    val lastDeliveredMs: Long? = null,
    val maintPendingCount: Long? = null,
    val maintCompletedCount: Long? = null,
    val nextMaintMs: Long? = null,
    val kilometersDrivenSum: Double? = null
)

private fun toEpochMs(d: Array<Int>): Long {
    if (d.size < 3) return 0L
    val (y, m, day) = d
    return java.time.LocalDate.of(y, m, day)
        .atStartOfDay()
        .toEpochSecond(java.time.ZoneOffset.UTC)
        .toLong() * 1000L
}

@Component
class VehicleStatusTopology {

    private val log = LoggerFactory.getLogger(VehicleStatusTopology::class.java)

    @Bean
    fun vehicleProcess(
        builder: StreamsBuilder,
        @Qualifier("reservationsStream") reservations: KStream<String, ReservationEvent>,
        @Qualifier("maintenancesStream") maintByVehicleRaw: KStream<String, MaintenanceEvent>
    ): KStream<String, VehicleAnalyticsDTO> {

        log.info("VehicleStatus topology building…")

        // Serde
        val vehicleSerde          = JsonSerde(VehicleEvent::class.java).apply { deserializer().ignoreTypeHeaders() }
        val maintenanceSerde      = JsonSerde(MaintenanceEvent::class.java).apply { deserializer().ignoreTypeHeaders() }
        val sumCountSerde         = JsonSerde(SumCount::class.java)
        val routeStatSerde        = JsonSerde(RouteStat::class.java)
        val lastEvalSerde         = JsonSerde(LastEvaluationDTO::class.java)
        val vehicleAggSerde       = JsonSerde(VehicleAgg::class.java)
        val vehicleAnalyticsSerde = JsonSerde(VehicleAnalyticsDTO::class.java)

        val VEH_STATS_OUT = "vehicle-stats"

        // Tabella snapshot veicoli (OK perché è un topic diverso)
        val vehiclesTable: KTable<String, VehicleEvent> =
            builder.table("reservations.public.vehicles", Consumed.with(Serdes.String(), vehicleSerde))

        // Re-key degli stream già iniettati
        val reservationsByVehicle: KStream<String, ReservationEvent> =
            reservations
                .filter { _, v -> v.vehicleId != null }
                .selectKey { _, v -> v.vehicleId.toString() }
                .peek { k, v -> log.info("[RES] vehicleId={}, status={}, eval={}, delivered={}", k, v.status, v.vehicleEvaluation, v.deliveredDate) }

        val maintByVehicle: KStream<String, MaintenanceEvent> =
            maintByVehicleRaw
                .filter { _, v -> v.vehicle_id != null }
                .selectKey { _, v -> v.vehicle_id.toString() }
                .peek { k, v -> log.info("[MAINT] vehicleId={}, status={}", k, v.status, ) }

        // ---- Metriche da reservations ----
        fun countByStatus(status: String, store: String): KTable<String, Long> =
            reservationsByVehicle
                .filter { _, v -> v.status.equals(status, ignoreCase = true) }
                .groupByKey(Grouped.with(Serdes.String(), JsonSerde(ReservationEvent::class.java)))
                .count(
                    Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>(store)
                        .withKeySerde(Serdes.String())
                        .withValueSerde(Serdes.Long())
                )

        val totalReservationsCount: KTable<String, Long> =
            reservationsByVehicle
                .groupByKey(Grouped.with(Serdes.String(), JsonSerde(ReservationEvent::class.java)))
                .count(
                    Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("total-res-per-vehicle")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(Serdes.Long())
                )

        val completedReservationsCount = countByStatus("COMPLETED", "count-completed")
        val canceledReservationsCount  = countByStatus("CANCELLED", "count-cancelled")
        val deletedReservationsCount   = countByStatus("DELETED",   "count-deleted")

        val kilometersDrivenSum: KTable<String, Double> =
            reservationsByVehicle
                .filter { _, v -> v.kilometersDriven != null && v.kilometersDriven > 0 }
                .groupByKey(Grouped.with(Serdes.String(), JsonSerde(ReservationEvent::class.java)))
                .aggregate(
                    { 0.0 },
                    { _, v, acc -> acc + v.kilometersDriven },
                    Materialized.`as`<String, Double, KeyValueStore<Bytes, ByteArray>>("kilometers-driven-sum")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(Serdes.Double())
                )


        // valutazioni (>0) → somma+count + count
        val evalSumCount: KTable<String, SumCount> =
            reservationsByVehicle
                .filter { _, v -> v.vehicleEvaluation > 0 }
                .groupByKey(Grouped.with(Serdes.String(), JsonSerde(ReservationEvent::class.java)))
                .aggregate(
                    { SumCount() },
                    { _, v, acc -> SumCount(acc.sum + v.vehicleEvaluation, acc.count + 1) },
                    Materialized.`as`<String, SumCount, KeyValueStore<Bytes, ByteArray>>("eval-sumcount")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(sumCountSerde)
                )

        val ratingsCount: KTable<String, Long> =
            reservationsByVehicle
                .filter { _, v -> v.vehicleEvaluation > 0 }
                .groupByKey(Grouped.with(Serdes.String(), JsonSerde(ReservationEvent::class.java)))
                .count(
                    Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("ratings-count")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(Serdes.Long())
                )

        // durata pianificata media (giorni)
        val plannedDaysAvg: KTable<String, SumCount> =
            reservationsByVehicle
                .mapValues { v -> diffDays(v.startDate, v.scheduledEndDate) } // Double?
                .filter { _, d -> d != null }
                .mapValues { d -> d!! } // Double non-null
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Double()))
                .aggregate(
                    { SumCount() },
                    { _, d, acc -> SumCount(acc.sum + d, acc.count + 1) },
                    Materialized.`as`<String, SumCount, KeyValueStore<Bytes, ByteArray>>("planned-days-sumcount")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(sumCountSerde)
                )

        // rotta più frequente per veicolo
        val routeCounts: KTable<String, Long> =
            reservationsByVehicle
                .filter { _, r -> !r.pickupAddress.isNullOrBlank() && !r.dropoffAddress.isNullOrBlank() }
                .map { _, r -> KeyValue("${r.vehicleId}|${r.pickupAddress}|${r.dropoffAddress}", 1L) }
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
                .count(
                    Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("route-count")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(Serdes.Long())
                )

        val mostFrequentRoute: KTable<String, RouteStat> =
            routeCounts
                .toStream()
                .map { key, cnt ->
                    val parts = key.split("|", limit = 3)
                    KeyValue(parts[0], RouteStat(parts.getOrElse(1) { "" }, parts.getOrElse(2) { "" }, cnt))
                }
                .groupByKey(Grouped.with(Serdes.String(), routeStatSerde))
                .reduce(
                    { a, b -> if (b.count >= a.count) b else a },
                    Materialized.`as`<String, RouteStat, KeyValueStore<Bytes, ByteArray>>("most-freq-route")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(routeStatSerde)
                )
        fun toEpochMs(d: Date): Long = d.time

        // ultima consegna e ultima valutazione
        val lastDeliveredMs: KTable<String, Long> =
            reservationsByVehicle
                .mapValues { v -> toEpochMs(v.deliveredDate) }
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
                .reduce(
                    { a, b -> kotlin.math.max(a, b) },
                    Materialized.`as`<String, Long, KeyValueStore<Bytes, ByteArray>>("last-delivered-ms")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(Serdes.Long())
                )



        val lastEvaluation: KTable<String, LastEvaluationDTO> =
            reservationsByVehicle
                .filter { _, v -> v.vehicleEvaluation > 0 }
                .mapValues { v -> LastEvaluationDTO(Date(toEpochMs(v.deliveredDate!!)), v.vehicleEvaluation, v.evaluationDescription) }
                .groupByKey(Grouped.with(Serdes.String(), lastEvalSerde))
                .reduce(
                    { a, b -> if (b.deliveredAt.time >= a.deliveredAt.time) b else a },
                    Materialized.`as`<String, LastEvaluationDTO, KeyValueStore<Bytes, ByteArray>>("last-evaluation")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(lastEvalSerde)
                )


        // ---- Metriche da maintenance (DELTA per eventType, senza ID) ----
        val countsSerde = JsonSerde(MaintCounts::class.java)

// mantieni 'maintByVehicle' (key = vehicleId) come nel tuo codice
        val maintCountsByVehicle: KTable<String, MaintCounts> =
            maintByVehicle
                .groupByKey(Grouped.with(Serdes.String(), maintenanceSerde))
                .aggregate(
                    { MaintCounts() }, // init
                    { _, m, acc ->
                        when (m.event) {
                            "MaintenanceUpserted" -> {
                                // nuova manutenzione inserita → pending +1
                                acc.copy(pending = acc.pending + 1)
                            }
                            "MaintenanceCompleted" -> {
                                // completata → completed +1 (nessun decremento pending, come richiesto)
                                acc.copy(completed = acc.completed + 1)
                            }
                            "MaintenanceUpdated" -> {
                                // transizione PENDING -> COMPLETED
                                acc.copy(
                                    pending = kotlin.math.max(0, acc.pending - 1),
                                    completed = acc.completed + 1
                                )
                            }
                            "MaintenanceDeleted" -> {
                                // cancellata da pending
                                acc.copy(pending = kotlin.math.max(0, acc.pending - 1))
                            }

                            else -> {
                                    log.info("Erorre, {}, {}", m.status, m.event)
                                    acc.copy(pending = kotlin.math.max(0, acc.pending - 1))

                            }
                        }
                    },
                    Materialized.`as`<String, MaintCounts, KeyValueStore<Bytes, ByteArray>>("maint-counts-by-vehicle")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(countsSerde)
                )

// (opzionale) debug
// maintCountsByVehicle.toStream().peek { veh, c -> log.info("[MAINT] veh={}, pending={}, completed={}", veh, c.pending, c.completed) }



        // ---- JOIN → DTO ----
        var agg: KTable<String, VehicleAgg> =
            vehiclesTable
                .mapValues { v -> VehicleAgg(vehicle = v) }
                .transformValues(
                    ValueTransformerWithKeySupplier<String, VehicleAgg, VehicleAgg> {
                        object : ValueTransformerWithKey<String, VehicleAgg, VehicleAgg> {
                            override fun init(context: ProcessorContext) {}
                            override fun transform(readOnlyKey: String, value: VehicleAgg): VehicleAgg = value
                            override fun close() {}
                        }
                    },
                    Materialized.`as`<String, VehicleAgg, KeyValueStore<Bytes, ByteArray>>("vehicle-agg-base")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(vehicleAggSerde)
                )

        fun <V> leftJoinInto(
            base: KTable<String, VehicleAgg>,
            other: KTable<String, V>,
            store: String,
            merge: (VehicleAgg, V?) -> VehicleAgg
        ): KTable<String, VehicleAgg> =
            base.leftJoin(other, { a, b -> merge(a, b) },
                Materialized.`as`<String, VehicleAgg, KeyValueStore<Bytes, ByteArray>>(store)
                    .withKeySerde(Serdes.String())
                    .withValueSerde(vehicleAggSerde)
            )

        agg = leftJoinInto(agg, evalSumCount,               "agg-eval-sumcount") { a, v -> a.copy(avgEval = v ?: a.avgEval) }
        agg = leftJoinInto(agg, ratingsCount,               "agg-ratings-count") { a, v -> a.copy(ratingsCount = v ?: 0) }
        agg = leftJoinInto(agg, totalReservationsCount,     "agg-total")         { a, v -> a.copy(totalCount = v ?: 0) }
        agg = leftJoinInto(agg, completedReservationsCount, "agg-completed")     { a, v -> a.copy(completedCount = v ?: 0) }
        agg = leftJoinInto(agg, canceledReservationsCount,  "agg-cancelled")     { a, v -> a.copy(cancelledCount = v ?: 0) }
        agg = leftJoinInto(agg, deletedReservationsCount,   "agg-deleted")       { a, v -> a.copy(deletedCount = v ?: 0) }
        agg = leftJoinInto(agg, plannedDaysAvg,             "agg-planned")       { a, v -> a.copy(avgPlannedDays = v ?: a.avgPlannedDays) }
        agg = leftJoinInto(agg, mostFrequentRoute,          "agg-route")         { a, v -> a.copy(mostFreqRoute = v ?: a.mostFreqRoute) }
        agg = leftJoinInto(agg, lastDeliveredMs,            "agg-last-delivered"){ a, v -> a.copy(lastDeliveredMs = v ?: a.lastDeliveredMs) }
        agg = leftJoinInto(agg, kilometersDrivenSum, "agg-kilometers-driven") { a, v ->
            a.copy(kilometersDrivenSum = v ?: a.kilometersDrivenSum)
        }

        /*
                agg = leftJoinInto(agg, maintPendingCount,          "agg-maint-pend")    { a, v -> a.copy(maintPendingCount = v ?: 0) }
                agg = leftJoinInto(agg, maintCompletedCount,        "agg-maint-comp")    { a, v -> a.copy(maintCompletedCount = v ?: 0) }
        */
        agg = leftJoinInto(agg, maintCountsByVehicle, "agg-maint-counts") { a, c ->
            a.copy(
                maintPendingCount   = c?.pending   ?: 0,
                maintCompletedCount = c?.completed ?: 0
            )
        }
        val dtoTable: KTable<String, VehicleAnalyticsDTO> =
            agg.mapValues { a ->
                val v = a.vehicle ?: return@mapValues null
                val avgEval        = a.avgEval?.let { if (it.count > 0) it.sum / it.count else null }
                val avgPlannedDays = a.avgPlannedDays?.let { if (it.count > 0) it.sum / it.count else null }
                VehicleAnalyticsDTO(
                    vehicleId = v.id,
                    licensePlate = v.licensePlate,
                    availability = v.availability,
                    kilometersTravelled = v.kilometersTravelled + (a.kilometersDrivenSum ?: 0.0),
                    pendingCleaning = v.pendingCleaning,
                    pendingRepairsFlag = v.pendingRepairsFlag,
                    minimumScore = v.minimumScore,

                    averageEvaluation = avgEval,
                    ratingsCount = a.ratingsCount ?: 0,

                    totalReservationsCount = a.totalCount ?: 0,
                    completedReservationsCount = a.completedCount ?: 0,
                    canceledReservationsCount = a.cancelledCount ?: 0,
                    deletedReservationsCount = a.deletedCount ?: 0,

                    averagePlannedDurationDays = avgPlannedDays,
                    mostFrequentRoute = a.mostFreqRoute,
                    lastReservationDeliveredAt = a.lastDeliveredMs?.let { Date(it) },

                    maintenancePendingCount = a.maintPendingCount ?: 0,
                    maintenanceCompletedCount = a.maintCompletedCount ?: 0,
                )
            }
                .filter { _, dto -> dto != null }
                .mapValues { dto -> dto!! }
                .transformValues(
                    ValueTransformerWithKeySupplier<String, VehicleAnalyticsDTO, VehicleAnalyticsDTO> {
                        object : ValueTransformerWithKey<String, VehicleAnalyticsDTO, VehicleAnalyticsDTO> {
                            override fun init(context: ProcessorContext) {}
                            override fun transform(readOnlyKey: String, value: VehicleAnalyticsDTO): VehicleAnalyticsDTO = value
                            override fun close() {}
                        }
                    },
                    Materialized.`as`<String, VehicleAnalyticsDTO, KeyValueStore<Bytes, ByteArray>>("vehicle-analytics-store")
                        .withKeySerde(Serdes.String())
                        .withValueSerde(vehicleAnalyticsSerde)
                )


        val debouncedOut: KStream<String, VehicleAnalyticsDTO> =
            dtoTable
                .groupBy({ key, value -> KeyValue(key, value) },
                    Grouped.with(Serdes.String(), vehicleAnalyticsSerde))
                .reduce(
                    // adder: quando arriva un nuovo valore -> tieni il nuovo
                    { _: VehicleAnalyticsDTO, newV: VehicleAnalyticsDTO -> newV },
                    // subtractor: quando viene “ritrattato” il vecchio -> lascia l’aggregato com’è
                    { agg: VehicleAnalyticsDTO, _: VehicleAnalyticsDTO -> agg }
                    // In caso di ambiguità SAM, puoi forzare i tipi:
                    // ValueReducer<VehicleAnalyticsDTO> { _, newV -> newV },
                    // ValueReducer<VehicleAnalyticsDTO> { agg, _ -> agg }
                )
                .suppress(
                    Suppressed.untilTimeLimit(
                        Duration.ofSeconds(1),
                        Suppressed.BufferConfig.unbounded()
                    )
                )
                .toStream()


        debouncedOut.peek { key, value -> log.info("[PUBLISH debounced] key={}, dto={}", key, value) }
        debouncedOut.to("vehicle-stats", Produced.with(Serdes.String(), vehicleAnalyticsSerde))
        /*dtoTable
            .toStream()
            .peek { k,v -> log.info("[PUBLISH NO-DEBOUNCE] {} -> {}", k, v) }
            .to("vehicle-stats", Produced.with(Serdes.String(), vehicleAnalyticsSerde))*/
        // Pubblica su topic compattato (upsert by key)
/*
        val out: KStream<String, VehicleAnalyticsDTO> = dtoTable.toStream()
        out.peek { key, value -> log.info("[PUBLISH] vehicleId={}, dto={}", key, value) }
        out.to(VEH_STATS_OUT, Produced.with(Serdes.String(), vehicleAnalyticsSerde))
*/

        log.info("VehicleStatus topology ready; producing to topic {}", VEH_STATS_OUT)
        return debouncedOut
    }

    private fun toEpochMs(epoch: Long): Long =
        if (epoch > 9_999_999_999L) {
            if (epoch >= 1_000_000_000_000L) epoch / 1000 else epoch
        } else epoch * 1000

    private fun diffDays(start: Array<Int>?, end: Array<Int>?): Double? {
        if (start == null || end == null || start.size < 3 || end.size < 3) return null
        val s = LocalDate.of(start[0], start[1], start[2]).atStartOfDay().toEpochSecond(ZoneOffset.UTC)
        val e = LocalDate.of(end[0], end[1], end[2]).atStartOfDay().toEpochSecond(ZoneOffset.UTC)
        if (e < s) return null
        return (e - s).toDouble() / 86_400.0
    }


}
