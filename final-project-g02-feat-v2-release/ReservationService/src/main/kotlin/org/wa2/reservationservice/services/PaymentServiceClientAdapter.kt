package org.wa2.reservationservice.services

import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.wa2.reservationservice.exceptions.WebClientException
import org.wa2.reservationservice.networkData.CreateOrderBody
import org.wa2.reservationservice.networkData.PaymentResponse


@Service
class PaymentServiceClientAdapter(
    private val paymentServiceClient: RestClient
) {

    fun createOrder(createOrderBody: CreateOrderBody): String? =
        paymentServiceClient.post()
            .uri("/orders")
            .contentType(APPLICATION_JSON)
            .body(createOrderBody)
            .retrieve()
            .onStatus(HttpStatusCode::isError) { _, response ->
                throw WebClientException(response.body.toString(), response.statusCode)
            }
            .body(String::class.java)

    fun getSummary(reservationId:Long):PaymentResponse?{
        return paymentServiceClient.get()
            .uri("/orders/payments/{reservationId}/summary", reservationId)
            .retrieve()
            .onStatus(HttpStatusCode::isError) { _, response ->
                throw WebClientException(response.body.toString(), response.statusCode)
            }
            .body(PaymentResponse::class.java)
    }

}