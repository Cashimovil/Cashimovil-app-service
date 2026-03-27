package com.e22.locker.domain.repo

import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.AuthResponse
import com.e22.locker.domain.model.ApiResponse

interface AuthRepo {

    suspend fun login(authRequest: AuthRequest): ApiResponse<AuthResponse>

    suspend fun logout(): Boolean

}