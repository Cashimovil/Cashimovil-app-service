package com.e22.locker.domain.usecase.payments

import com.e22.locker.data.models.payments.PaymentResponse
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.presentation.PaymentsRepository
import javax.inject.Inject

class PaymentsUseCaseImpl @Inject constructor(
    private val paymentsRepository: PaymentsRepository
) : PaymentsUseCase {

    override suspend fun run(): ApiResponse<PaymentsResponse> {
        return paymentsRepository.fetchPayments()
    }

    override suspend fun run(id: Int, skip: Int): ApiResponse<PaymentsPaginationResponse> {
        return paymentsRepository.fetchPaymentsWithLimit(id, skip)
    }


    override suspend fun run(id: String): ApiResponse<PaymentResponse> {
        return paymentsRepository.fetchPayment(id)
    }
}
