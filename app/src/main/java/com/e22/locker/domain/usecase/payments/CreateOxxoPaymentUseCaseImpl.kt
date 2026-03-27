package com.e22.locker.domain.usecase.payments

import com.e22.locker.data.models.payments.OxxoPayCreateRequest
import com.e22.locker.data.models.payments.OxxoPayCreateResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.payments.OxxoPaymentsRepository
import javax.inject.Inject


class CreateOxxoPaymentUseCaseImpl @Inject constructor(
    private val oxxoPaymentsRepository: OxxoPaymentsRepository
) : CreateOxxoPaymentUseCase {

    override suspend fun run(createRequest: OxxoPayCreateRequest): ApiResponse<OxxoPayCreateResponse> {
        return oxxoPaymentsRepository.createOxxoPayPayment(createRequest)
    }
}