package com.e22.locker.domain.usecase.token

import com.e22.locker.data.models.TokenRefresh
import com.e22.locker.data.models.TokenService
import com.e22.locker.domain.model.ApiResponse

interface TokenRefreshUseCase {
    suspend fun run(): ApiResponse<TokenRefresh>
    suspend fun runInt(): TokenService
}