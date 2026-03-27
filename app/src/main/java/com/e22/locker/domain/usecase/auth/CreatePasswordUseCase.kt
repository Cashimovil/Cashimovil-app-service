package com.e22.locker.domain.usecase.auth

import com.e22.locker.data.models.auth.CreatePassswordResponse
import com.e22.locker.data.models.auth.CreatePasswordRequest
import com.e22.locker.domain.model.ApiResponse

interface CreatePasswordUseCase {
    suspend fun run(createPasswordRequest: CreatePasswordRequest): ApiResponse<CreatePassswordResponse>
}