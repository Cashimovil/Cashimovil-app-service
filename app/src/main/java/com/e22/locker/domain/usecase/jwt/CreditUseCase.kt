package com.e22.locker.domain.usecase.jwt

import com.e22.locker.data.models.credits.CreditResponse
import com.e22.locker.domain.model.ApiResponse

interface CreditUseCase {
    suspend fun run(idCredit: String): ApiResponse<CreditResponse>
}