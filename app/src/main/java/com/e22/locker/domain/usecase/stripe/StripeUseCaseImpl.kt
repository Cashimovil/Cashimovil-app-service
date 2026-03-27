package com.e22.locker.domain.usecase.stripe

import com.e22.locker.data.models.stripe.PaymentIntentData
import com.e22.locker.data.models.stripe.PaymentSessionResponse
import com.e22.locker.data.models.stripe.PaymentSheetRequest
import com.e22.locker.data.models.stripe.PaymentSheetResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.stripe.StripeRepository
import javax.inject.Inject

class StripeUseCaseImpl @Inject constructor(
    private val stripeRepository: StripeRepository
) : StripeUseCase {
    override suspend fun runSdk(paymentSheetRequest: PaymentSheetRequest): ApiResponse<PaymentSheetResponse> {

        return try {
            return stripeRepository.createPaymentSheet(paymentSheetRequest)
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

    override suspend fun runWebView(paymentId: String): ApiResponse<PaymentSessionResponse> {

        return try {
            return stripeRepository.createPaymentWebView(paymentId)
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

    override suspend fun runGetIntentData(paymentIntentId: String): ApiResponse<PaymentIntentData> {
        return try {
            return stripeRepository.getPaymentIntentData(paymentIntentId)
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

}