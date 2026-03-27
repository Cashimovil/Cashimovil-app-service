package com.e22.locker.domain.usecase.payments

import com.e22.locker.data.models.payments.OxxoPayCreateRequest
import com.e22.locker.data.models.payments.OxxoPayCreateResponse
import com.e22.locker.domain.model.ApiResponse

interface CreateOxxoPaymentUseCase {
    suspend fun run(createRequest: OxxoPayCreateRequest): ApiResponse<OxxoPayCreateResponse>
}