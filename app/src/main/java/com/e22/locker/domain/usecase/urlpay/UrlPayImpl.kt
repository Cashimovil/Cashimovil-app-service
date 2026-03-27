package com.e22.locker.domain.usecase.urlpay

import com.e22.locker.data.models.UrlPay
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.UrlPayService
import javax.inject.Inject

class UrlPayImpl @Inject constructor(
    private val urlPayService: UrlPayService
) : UrlPayUseCase {

    override suspend fun run(idContrato: String): ApiResponse<UrlPay> {
        // Aquí haces la llamada al servicio
        return try {
            val response = urlPayService.getUrlPay(idContrato)
            if (response.isSuccessful) {
                ApiResponse.Success(response.body()!!)
            } else {
                ApiResponse.Error(message = "Error: ${response.message()}")
            }
        } catch (e: Exception) {
            ApiResponse.Error(message = "Exception: ${e.localizedMessage}")
        }
    }
}
