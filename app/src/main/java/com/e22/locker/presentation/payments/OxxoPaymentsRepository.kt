package com.e22.locker.presentation.payments

import com.e22.locker.data.models.payments.OxxoPayCreateRequest
import com.e22.locker.data.models.payments.OxxoPayCreateResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.payments.OxxoPayService
import javax.inject.Inject

class OxxoPaymentsRepository @Inject constructor(
    private val oxxoPayService: OxxoPayService
) {
    suspend fun createOxxoPayPayment(paymentRequest: OxxoPayCreateRequest): ApiResponse<OxxoPayCreateResponse> {
        return try {
            return oxxoPayService.createOxxoPayPayment(paymentRequest).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }
}