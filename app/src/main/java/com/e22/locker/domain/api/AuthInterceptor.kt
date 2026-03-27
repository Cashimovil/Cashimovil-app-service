package com.e22.locker.domain.api

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    @NetworkModule.SavedToken private val authTokenProvider: Flow<String>
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = runBlocking { authTokenProvider.first() }
        val newRequest = originalRequest.newBuilder()
            .apply {
                header("Authorization", "Bearer $token")
            }
            .build()

        return chain.proceed(newRequest)
    }
}