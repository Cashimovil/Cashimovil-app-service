package com.e22.locker.data.models.stripe


data class PaymentSessionResponse(
    //val data: PaymentSessionData
    var paymentUrl: String
)

data class PaymentSessionData(
    var paymentUrl: String
)

data class PaymentIntentData(
    var method: String
)