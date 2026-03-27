package com.e22.locker.domain.usecase.auth

import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.AuthResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.AuthService
import jakarta.inject.Inject


class LoginUseCaseImpl @Inject constructor(
    private val authService: AuthService
) : LoginUseCase {

    override suspend fun run(authRequest: AuthRequest): ApiResponse<AuthResponse> {
        val response = authService.loginUser(authRequest)  // Llamada a la API
        return response.safeExecute()  // Aquí procesamos y retornamos la respuesta
    }

}

