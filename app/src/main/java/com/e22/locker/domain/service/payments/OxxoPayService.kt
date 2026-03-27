package com.e22.locker.domain.service.payments

import com.e22.locker.data.models.payments.OxxoPayCreateRequest
import com.e22.locker.data.models.payments.OxxoPayCreateResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface OxxoPayService {

    @POST("/api/oxxo-pay/create")
    suspend fun createOxxoPayPayment(
        @Body paymentRequest: OxxoPayCreateRequest
    ): Response<OxxoPayCreateResponse>

}