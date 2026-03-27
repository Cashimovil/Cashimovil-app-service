package com.e22.locker.domain.service

import com.e22.locker.data.models.UrlPay
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface UrlPayService {

    @GET("/api/v1/onboarding/contract/{idContrato}")
    //@GET("/v1/onboarding/sign")
    suspend fun getUrlPay(
        @Path("idContrato") idContrato: String
    ): Response<UrlPay>

}