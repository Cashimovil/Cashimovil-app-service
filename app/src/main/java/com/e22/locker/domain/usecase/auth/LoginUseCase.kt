package com.e22.locker.domain.usecase.auth

import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.AuthResponse
import com.e22.locker.domain.model.ApiResponse

interface LoginUseCase {
    suspend fun run(authRequest: AuthRequest): ApiResponse<AuthResponse>
}