package com.e22.locker.domain.service

import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.AuthResponse
import com.e22.locker.data.models.auth.CreatePassswordResponse
import com.e22.locker.data.models.auth.CreatePasswordRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {

    @POST("/api/auth")
    suspend fun loginUser(
        @Body credentials: AuthRequest
    ): Response<AuthResponse>

    @POST("/api/auth/create-password")
        suspend fun createPassword(
            @Body credentials: CreatePasswordRequest
        ): Response<CreatePassswordResponse>

}