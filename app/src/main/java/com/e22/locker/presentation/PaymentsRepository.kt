package com.e22.locker.presentation

import com.e22.locker.data.models.payments.PaymentResponse
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.payments.PaymentsService
import javax.inject.Inject

class PaymentsRepository @Inject constructor(
    private val apiService: PaymentsService
) {
    suspend fun fetchPayments(): ApiResponse<PaymentsResponse> {
        return try {
            return apiService.getAllPayments().safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

    suspend fun fetchPaymentsWithLimit(
        limit: Int,
        skip: Int
    ): ApiResponse<PaymentsPaginationResponse> {
        return try {
            return apiService.getPaymentWithLimit(limit, skip).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }


    suspend fun fetchPayment(
        paymentId: String,
    ): ApiResponse<PaymentResponse> {
        return try {
            return apiService.getPaymentById(paymentId).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payment")
        }
    }

}
