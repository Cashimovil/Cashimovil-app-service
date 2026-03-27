package com.e22.locker.domain.usecase.jwt

import com.e22.locker.data.models.credits.CreditResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.credit.CreditService
import javax.inject.Inject

class CreditUseCaseImpl @Inject constructor(
    private val creditService: CreditService
) : CreditUseCase {

    override suspend fun run(idCredit: String): ApiResponse<CreditResponse> {
        return creditService.getCredit(idCredit).safeExecute()
    }
}