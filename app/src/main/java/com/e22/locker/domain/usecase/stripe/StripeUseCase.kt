package com.e22.locker.domain.usecase.stripe

import com.e22.locker.data.models.stripe.PaymentIntentData
import com.e22.locker.data.models.stripe.PaymentSessionResponse
import com.e22.locker.data.models.stripe.PaymentSheetRequest
import com.e22.locker.data.models.stripe.PaymentSheetResponse
import com.e22.locker.domain.model.ApiResponse

interface StripeUseCase {
    suspend fun runSdk(paymentSheetRequest: PaymentSheetRequest): ApiResponse<PaymentSheetResponse>
    suspend fun runWebView(paymentId: String): ApiResponse<PaymentSessionResponse>
    suspend fun runGetIntentData(paymentId: String): ApiResponse<PaymentIntentData>
}
