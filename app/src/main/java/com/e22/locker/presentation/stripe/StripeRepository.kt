package com.e22.locker.presentation.stripe

import com.e22.locker.data.models.stripe.PaymentIntentData
import com.e22.locker.data.models.stripe.PaymentSessionResponse
import com.e22.locker.data.models.stripe.PaymentSheetRequest
import com.e22.locker.data.models.stripe.PaymentSheetResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.stripe.StripeService
import javax.inject.Inject

class StripeRepository @Inject constructor(
    private val stripeService: StripeService
) {

    suspend fun createPaymentSheet(paymentSheetRequest: PaymentSheetRequest): ApiResponse<PaymentSheetResponse> {
        return try {
            return stripeService.createPaymentIntent(paymentSheetRequest).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

    suspend fun createPaymentWebView(paymentId: String): ApiResponse<PaymentSessionResponse> {
        return try {
            return stripeService.createPaymentWebView(paymentId).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

    suspend fun getPaymentIntentData(paymentIntentId: String): ApiResponse<PaymentIntentData> {
        return try {
            return stripeService.getPaymentIntentData(paymentIntentId).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }
}