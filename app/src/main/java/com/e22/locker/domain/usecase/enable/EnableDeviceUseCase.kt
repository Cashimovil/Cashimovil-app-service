package com.e22.locker.domain.usecase.enable

import com.e22.locker.data.models.enabledevice.EnableDeviceResponse
import com.e22.locker.domain.model.ApiResponse

interface EnableDeviceUseCase {

    suspend fun run(
        imei1: String,
        imei2: String,
        user: String,
        password: String
    ): ApiResponse<EnableDeviceResponse>

}