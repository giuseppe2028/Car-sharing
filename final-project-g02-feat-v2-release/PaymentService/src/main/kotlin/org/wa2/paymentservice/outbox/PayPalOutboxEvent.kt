package org.wa2.paymentservice.outbox

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import jakarta.persistence.*
import org.wa2.paymentservice.entities.BaseEntity


@Entity
@Table(name = "paypal_outbox_events")
@SequenceGenerator(name = "outbox_payment_order_seq_gen", sequenceName = "outbox_payment_order_seq", allocationSize = 1)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class PayPalOutboxEvent(

    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "outbox_payment_order_seq_gen")
    @Id
    val id:Long = 0L,

    @Column(nullable = false)
    @JsonProperty("paypal_token")
    val paypalToken: String,

    @Column(nullable = false)
    @JsonProperty("payer_id")
    val payerId: String,

    @Column(nullable = false)
    val status:String,

    @Column(nullable = false)
    val reservationId:Long
):BaseEntity()