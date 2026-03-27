package com.e22.locker.domain.repo

import com.e22.locker.data.models.UrlPay
import com.e22.locker.domain.model.ApiResponse

interface UrlPayRepo {

    suspend fun getUrlPay(idContrato: String): ApiResponse<UrlPay>
}