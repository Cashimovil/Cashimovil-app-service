package com.e22.locker.domain.service.payments

import com.e22.locker.data.models.payments.PaymentResponse
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PaymentsService {

    @GET("/api/payments/all?")
    suspend fun getAllPayments(): Response<PaymentsResponse>

    @GET("/api/payments/")
    suspend fun getPaymentWithLimit(
        @Query("$" + "limit") limit: Int,
        @Query("$" + "skip") skip: Int = 0
    ): Response<PaymentsPaginationResponse>


    @GET("/api/payments/get-payment/{id}")
    suspend fun getPaymentById(
        @Path("id") id: String
    ): Response<PaymentResponse>

}