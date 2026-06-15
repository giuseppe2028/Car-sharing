package org.wa2.reservationservice.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpRequest
import org.springframework.http.client.ClientHttpRequestExecution
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.http.client.ClientHttpResponse
import org.springframework.web.client.RestClient
import org.wa2.reservationservice.utils.AuthenticationUtils

@Configuration
class RestClientConfig(
    private val authenticationUtils: AuthenticationUtils,
    @Value("\${user.service.base-url}") private val userServiceBaseUrl: String,
    @Value("\${payment.service.base-url}") private val paymentServiceBaseUrl: String
) {

    @Bean
    fun paymentServiceClient(): RestClient {
        return RestClient.builder()
            .baseUrl(paymentServiceBaseUrl)
            .requestInterceptor(bearerAuthInterceptor())
            .build()
    }

    @Bean
    fun userServiceClient(): RestClient {
        return RestClient.builder()
            .baseUrl(userServiceBaseUrl)
            .requestInterceptor(bearerAuthInterceptor())
            .build()
    }

    private fun bearerAuthInterceptor(): ClientHttpRequestInterceptor {
        return ClientHttpRequestInterceptor { request: HttpRequest, body: ByteArray, execution: ClientHttpRequestExecution ->
            val token = authenticationUtils.getAccessToken()
            request.headers.setBearerAuth(token)
            execution.execute(request, body)
        }
    }
}
