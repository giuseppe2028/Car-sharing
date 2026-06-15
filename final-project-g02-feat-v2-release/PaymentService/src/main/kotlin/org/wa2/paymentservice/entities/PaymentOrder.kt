package org.wa2.paymentservice.entities

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*
import org.wa2.paymentservice.enums.*
import org.wa2.paymentservice.enums.Currency

@Entity
@Table(name = "payment_order")
@SequenceGenerator(name = "payment_order_seq_gen", sequenceName = "payment_order_seq", allocationSize = 1)

class PaymentOrder (
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_order_seq_gen")
    var id: Long? = null,

    @Column(nullable = false)
    var reservationId: Long,

    @Column(nullable = false)
    var amount: Double,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var currency: Currency = Currency.EUR,

    @Column(nullable = false)
    var status:String = PaymentStatus.CREATED.value,

    @Column(name = "payment_system")
    var paymentSystem:String? = null,

    @Column(name = "paypal_order_id")
    var paypalOrderId: String? = null,


    @Column(name = "customer_id")
    val customerId: Long? = null,


    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime? = null,

    @Column(name = "billing_address")
    var billingAddress: String? = null,

    var country: String? = null,

    @Column(name = "zip_code")
    var zipCode: String? = null,

)

