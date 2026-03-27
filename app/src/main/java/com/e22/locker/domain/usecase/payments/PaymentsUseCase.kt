package com.e22.locker.domain.usecase.payments;

import com.e22.locker.data.models.payments.PaymentResponse
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.model.ApiResponse

interface PaymentsUseCase {
    suspend fun run(): ApiResponse<PaymentsResponse>
    suspend fun run(id: Int, skip: Int): ApiResponse<PaymentsPaginationResponse>
    suspend fun run(id: String): ApiResponse<PaymentResponse>
}
