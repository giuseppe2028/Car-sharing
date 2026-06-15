// src/main/kotlin/org/wa2/analyticsservice/api/VehicleAnalyticsController.kt
package org.wa2.analyticsservice.controllers

import org.apache.kafka.streams.KafkaStreams
import org.apache.kafka.streams.StoreQueryParameters
import org.apache.kafka.streams.state.QueryableStoreTypes
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.kafka.config.StreamsBuilderFactoryBean
import org.springframework.web.bind.annotation.*
import org.wa2.analyticsservice.dtos.PaymentAnalyticsDTO
import org.wa2.analyticsservice.dtos.VehicleAnalyticsDTO
import org.wa2.analyticsservice.model.GlobalAnalytics
import org.wa2.analyticsservice.services.AnalyticsServiceImpl

@RestController
@RequestMapping("/api/v1")
class VehicleAnalyticsController(
    private val ksFactory: StreamsBuilderFactoryBean
) {
    private val logger: Logger = LoggerFactory.getLogger(VehicleAnalyticsController::class.java)

    @GetMapping("/stats/vehicle/{vehicleId}")
    fun getAnalyticsByVehicle(@PathVariable vehicleId: String): ResponseEntity<VehicleAnalyticsDTO> {

        logger.info("Chiamata ricevuta");
        val ks: KafkaStreams = ksFactory.kafkaStreams ?: return ResponseEntity.status(503).build()
        val store: ReadOnlyKeyValueStore<String, VehicleAnalyticsDTO> =
            ks.store(
                StoreQueryParameters.fromNameAndType(
                    "vehicle-analytics-store",
                    QueryableStoreTypes.keyValueStore<String, VehicleAnalyticsDTO>()
                )
            )
        val dto = store.get(vehicleId).also {
            logger.info("IQ hit vehicleId={}, dto={}", vehicleId, it)
        }

        return dto?.let {
            logger.info("Returning 200 for vehicleId={}, body={}", vehicleId, it)
            ResponseEntity.ok(it)
        } ?: run {
            logger.info("Returning 404 for vehicleId={}", vehicleId)
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/stats/general")
    fun getGeneralAnalytics(): ResponseEntity<GlobalAnalytics> {
        logger.info("Chiamata ricevuta per /stats/general")

        val ks: KafkaStreams = ksFactory.kafkaStreams ?: return ResponseEntity.status(503).build()
        val store: ReadOnlyKeyValueStore<String, GlobalAnalytics> =
            ks.store(
                StoreQueryParameters.fromNameAndType(
                    "global-analytics-store",
                    QueryableStoreTypes.keyValueStore<String, GlobalAnalytics>()
                )
            )

        val dto = store.get("GLOBAL").also {
            logger.info("IQ hit key=GLOBAL, dto={}", it)
        }

        return dto?.let {
            logger.info("Returning 200 body={}", it)
            ResponseEntity.ok(it)
        } ?: run {
            logger.info("Returning 404 - no GlobalAnalytics found")
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/stats/payments")
    fun getAnalyticsByPayments(): ResponseEntity<PaymentAnalyticsDTO> {
        logger.info("GET /stats/payments")
        val ks: KafkaStreams = ksFactory.kafkaStreams ?: return ResponseEntity.status(503).build()

        val store: ReadOnlyKeyValueStore<String, PaymentAnalyticsDTO> = ks.store(
            StoreQueryParameters.fromNameAndType(
                "payment-analytics-store",
                QueryableStoreTypes.keyValueStore<String, PaymentAnalyticsDTO>()
            )
        )

        val dto = store.get("GLOBAL").also {
            logger.info("IQ hit key=GLOBAL, dto={}", it)
        }

        return dto?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

}
