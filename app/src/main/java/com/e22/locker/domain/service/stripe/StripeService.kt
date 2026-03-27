package com.e22.locker.domain.service.stripe

import com.e22.locker.data.models.stripe.PaymentIntentData
import com.e22.locker.data.models.stripe.PaymentSessionResponse
import com.e22.locker.data.models.stripe.PaymentSheetRequest
import com.e22.locker.data.models.stripe.PaymentSheetResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface StripeService {

    @POST("/api/android-stripe/payment-sheet")
    suspend fun createPaymentIntent(
        @Body paymentIntentParams: PaymentSheetRequest
    ): Response<PaymentSheetResponse>

    @POST("/api/payments/{id}")
    suspend fun createPaymentWebView(
        @Path("id") id: String
    ): Response<PaymentSessionResponse>

    @POST("/api/android-stripe/payment-intent/")
    suspend fun getPaymentIntentData(
        @Path("paymentIntentId") id: String
    ): Response<PaymentIntentData>


}