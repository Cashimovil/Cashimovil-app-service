package com.e22.locker.domain.usecase.enable

import com.e22.locker.data.models.enabledevice.EnableDeviceRequest
import com.e22.locker.data.models.enabledevice.EnableDeviceResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.enable.EnableService
import jakarta.inject.Inject

class EnableDeviceUseCaseImpl @Inject constructor(
    private val enableDeviceRepository: EnableService
) : EnableDeviceUseCase {

    override suspend fun run(
        imei1: String,
        imei2: String,
        user: String,
        password: String
    ): ApiResponse<EnableDeviceResponse> {

        val response = enableDeviceRepository.enableDevice(
            EnableDeviceRequest(
                imei1 = imei1,
                imei2 = imei2,
                email = user,
                password = password
            )
        )

        return response.safeExecute()
    }
}