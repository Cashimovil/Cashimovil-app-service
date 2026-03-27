package com.e22.locker.domain.usecase.auth

import com.e22.locker.data.models.auth.CreatePassswordResponse
import com.e22.locker.data.models.auth.CreatePasswordRequest
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.AuthService
import javax.inject.Inject

class CreatePasswordUseCaseImpl @Inject constructor(
    private val authService: AuthService
) : CreatePasswordUseCase {
    override suspend fun run(createPasswordRequest: CreatePasswordRequest): ApiResponse<CreatePassswordResponse> {
        return authService.createPassword(createPasswordRequest).safeExecute()
    }
}
