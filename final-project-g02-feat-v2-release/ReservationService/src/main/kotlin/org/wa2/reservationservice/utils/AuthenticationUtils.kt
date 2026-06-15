package org.wa2.reservationservice.utils

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.*
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestTemplate

@Component
class AuthenticationUtils(
    @Value("\${spring.security.oauth2.client.registration.keycloak.client-id}") private val clientId: String,
    @Value("\${spring.security.oauth2.client.registration.keycloak.client-secret}") private val clientSecret: String,
    @Value("\${spring.security.oauth2.client.provider.keycloak.token-uri}") private val tokenUri: String
) {

    private val restTemplate = RestTemplate()

    fun getAccessToken(): String {
        println("WWW: $clientId $clientSecret $tokenUri")
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_FORM_URLENCODED
        }

        val body = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", clientId)
            add("client_secret", clientSecret)
        }

        val request = HttpEntity(body, headers)
        val response = restTemplate.postForEntity(tokenUri, request, Map::class.java)
        return response.body?.get("access_token") as String
    }
}
