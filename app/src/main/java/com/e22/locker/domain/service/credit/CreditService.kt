package com.e22.locker.domain.service.credit

import com.e22.locker.data.models.credits.CreditResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface CreditService {
    @GET("/api/credits/{creditId}")
    suspend fun getCredit(
        @Path("creditId") id: String
    ): Response<CreditResponse>
}