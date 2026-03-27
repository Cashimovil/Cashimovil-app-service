package com.e22.locker.domain.usecase.urlpay

import com.e22.locker.data.models.UrlPay
import com.e22.locker.domain.model.ApiResponse

interface UrlPayUseCase {
    suspend fun run(idContrato: String): ApiResponse<UrlPay>
}