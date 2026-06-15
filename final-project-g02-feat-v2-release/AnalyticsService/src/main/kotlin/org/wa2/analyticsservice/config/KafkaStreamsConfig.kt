// org/wa2/analyticsservice/config/KafkaStreamsConfig.kt
package org.wa2.analyticsservice.config

import org.apache.kafka.clients.admin.NewTopic
import org.apache.kafka.common.serialization.Serdes
import org.apache.kafka.streams.StreamsConfig
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafkaStreams
import org.springframework.kafka.annotation.KafkaStreamsDefaultConfiguration
import org.springframework.kafka.config.KafkaStreamsConfiguration
import org.springframework.kafka.config.TopicBuilder

@Configuration
@EnableKafkaStreams
class KafkaStreamsConfig(
    @Value("\${spring.kafka.bootstrap-servers}") private val bootstrap: String,
    @Value("\${spring.kafka.streams.application-id}") private val appId: String,
    @Value("\${spring.kafka.streams.state-dir:\${user.home}/.kstreams/analytics}") private val stateDir: String
) {
    @Bean(name = [KafkaStreamsDefaultConfiguration.DEFAULT_STREAMS_CONFIG_BEAN_NAME])
    fun kStreamsConfigs(): KafkaStreamsConfiguration {
        val props = mutableMapOf<String, Any>(
            StreamsConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrap,
            StreamsConfig.APPLICATION_ID_CONFIG to appId,
            StreamsConfig.STATE_DIR_CONFIG to stateDir,
            StreamsConfig.PROCESSING_GUARANTEE_CONFIG to "exactly_once_v2",
            StreamsConfig.COMMIT_INTERVAL_MS_CONFIG to 1000,
            StreamsConfig.NUM_STREAM_THREADS_CONFIG to 1, // dev: 1 thread è sufficiente
            StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG to Serdes.String()::class.java,
            StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG to Serdes.ByteArray()::class.java
        )
        return KafkaStreamsConfiguration(props)
    }

    @Bean
    fun vehicleStatsTopic(): NewTopic =
        TopicBuilder.name("vehicle-stats")
            .partitions(1)
            .replicas(1)
            .compact()
            .build()

    @Bean
    fun reservationStatsTopic(): NewTopic =
        TopicBuilder.name("reservation-stats")
            .partitions(1)
            .replicas(1)
            .build() // normale delete policy

    @Bean
    fun paymentStatsTopic(): NewTopic =
        TopicBuilder.name("payment-stats")
            .partitions(1)
            .replicas(1)
            .build() // normale delete policy

    @Bean
    fun reervationVehiclesTopic(): NewTopic =
        TopicBuilder.name("reservations.public.vehicles")
            .partitions(1)
            .replicas(1)
            .build() // normale delete policy
    @Bean
    fun analyticsStatusTopic(): NewTopic =
        TopicBuilder.name("payments.analytics.status_changed")
            .partitions(1)
            .replicas(1)
            .build() // normale delete policy

}
