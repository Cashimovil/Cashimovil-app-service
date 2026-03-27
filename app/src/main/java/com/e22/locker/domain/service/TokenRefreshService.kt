package com.e22.locker.domain.service

import com.e22.locker.data.models.TokenRefresh
import retrofit2.Response
import retrofit2.http.GET

interface TokenRefreshService {

    @GET("/api/auth/refresh-token")
    suspend fun getTokenRefresh(
    ): Response<TokenRefresh>

}