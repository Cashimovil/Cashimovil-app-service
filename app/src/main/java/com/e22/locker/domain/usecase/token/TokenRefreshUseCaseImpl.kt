package com.e22.locker.domain.usecase.token

import com.e22.locker.data.models.TokenRefresh
import com.e22.locker.data.models.TokenService
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.TokenRefreshService
import javax.inject.Inject

class TokenRefreshUseCaseImpl @Inject constructor(
    private val tokenRefreshService: TokenRefreshService
) : TokenRefreshUseCase {

    override suspend fun run(): ApiResponse<TokenRefresh> {
        val response = tokenRefreshService.getTokenRefresh()
        return response.safeExecute()
    }

    override suspend fun runInt(): TokenService {
        val response = tokenRefreshService.getTokenRefresh()
        return TokenService(
            accessToken = response.body()?.accessToken ?: "",
            code = response.code(),
        )
    }

}