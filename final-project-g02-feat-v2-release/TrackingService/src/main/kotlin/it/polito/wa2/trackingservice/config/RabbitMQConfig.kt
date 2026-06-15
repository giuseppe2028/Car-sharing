package it.polito.wa2.trackingservice.config

import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.Queue
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.integration.channel.DirectChannel
import org.springframework.integration.core.MessageProducer
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory
import org.springframework.integration.mqtt.core.MqttPahoClientFactory
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter
import org.springframework.messaging.MessageChannel


@Configuration
class MqttConfig(
    @Value("\${mqtt.broker-url}") private val brokerUrl: String,
    @Value("\${mqtt.username}") private val username: String,
    @Value("\${mqtt.password}") private val password: String,
    @Value("\${mqtt.client-id}") private val clientId: String
) {

    @Bean
    fun mqttClientFactory(): MqttPahoClientFactory {
        val options = MqttConnectOptions()
        options.serverURIs = arrayOf(brokerUrl)
        options.userName = username
        options.password = password.toCharArray()
        val factory = DefaultMqttPahoClientFactory()
        factory.connectionOptions = options
        return factory
    }

    @Bean
    fun inboundChannelAdapter(): MessageProducer {
        val adapter = MqttPahoMessageDrivenChannelAdapter(
            clientId + "_inbound",
            mqttClientFactory(),
            "fleet/tracking"
        )
        adapter.outputChannel = mqttInputChannel()
        return adapter
    }

    @Bean
    fun mqttInputChannel(): MessageChannel = DirectChannel()
}
