package com.e22.locker.domain.api

import jakarta.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

class LoggingInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val responseBodyString = response.peekBody(1024 * 1024).string() //1mb limit

        println("Request URL: ${request.url}")
        println("Response Code: ${response.code}")
        println("Response Body (raw): $responseBodyString")

        return response
    }
}
