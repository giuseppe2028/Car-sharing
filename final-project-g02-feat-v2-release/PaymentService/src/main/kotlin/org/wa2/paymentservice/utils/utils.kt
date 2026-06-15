package org.wa2.paymentservice.utils

import com.paypal.sdk.models.PaymentSourceResponse

fun findPaymentSystem(payment: PaymentSourceResponse): String {
    return when {
        payment.paypal != null -> "PAYPAL"
        payment.card != null -> "CARD"
        payment.bancontact != null -> "BANCONTACT"
        payment.ideal != null -> "IDEAL"
        payment.sofort != null -> "SOFORT"
        payment.applePay != null -> "APPLEPAY"
        payment.googlePay != null -> "GOOGLEPAY"
        payment.eps != null -> "EPS"
        payment.giropay != null -> "GIROPAY"
        payment.p24 != null -> "P24"
        payment.trustly != null -> "TRUSTLY"
        else -> "UNKNOWN"
    }
}