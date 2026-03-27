package com.e22.locker.data.models.stripe

data class PaymentSheetResponse(
    val data: StripeData

)

data class StripeData(
    val paymentIntent: String,
    val ephemeralKey: String,
    val customer: String,
    val publishableKey: String
)
