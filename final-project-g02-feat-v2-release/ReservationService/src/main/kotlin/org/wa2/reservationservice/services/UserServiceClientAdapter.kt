package org.wa2.reservationservice.services

import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.wa2.reservationservice.exceptions.WebClientException
import org.wa2.reservationservice.networkData.UserElegibilityResponse
import org.wa2.reservationservice.networkData.UserModifyElegibilityRequest
import org.wa2.reservationservice.networkData.UserResponse

@Service
class UserServiceClientAdapter(
    private val userServiceClient: RestClient
) {

    fun getUserById(userId: Long): UserResponse? =
        userServiceClient.get()
            .uri("/users/{id}", userId)
            .retrieve()
            .onStatus(HttpStatusCode::isError) { _, response ->
                throw WebClientException(response.body.toString(), response.statusCode)
            }
            .body(UserResponse::class.java)

    fun getUserByUsername(username: String): UserResponse? =
        userServiceClient.get()
            .uri("/users/username/{username}", username)
            .retrieve()
            .onStatus(HttpStatusCode::isError) { _, response ->
                throw WebClientException(response.body.toString(), response.statusCode)
            }
            .body(UserResponse::class.java)

    fun getEligibility(userId: Long): UserElegibilityResponse? =
        userServiceClient.get()
            .uri("/customers/{id}/eligibility", userId)
            .retrieve()
            .onStatus(HttpStatusCode::isError) { _, response ->
                throw WebClientException(response.body.toString(), response.statusCode)
            }
            .body(UserElegibilityResponse::class.java)

    fun patchEligibility(userId: Long, req: UserModifyElegibilityRequest): UserResponse? =
        userServiceClient.patch()
            .uri("/users/{id}", userId)
            .contentType(APPLICATION_JSON)
            .body(req)
            .retrieve()
            .onStatus(HttpStatusCode::isError) { _, response ->
                throw WebClientException(response.body.toString(), response.statusCode)
            }
            .body(UserResponse::class.java)
}