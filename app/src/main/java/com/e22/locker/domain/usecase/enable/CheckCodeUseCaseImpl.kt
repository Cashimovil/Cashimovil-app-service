package com.e22.locker.domain.usecase.enable

import com.e22.locker.data.models.enabledevice.CheckCodeRequest
import com.e22.locker.data.models.enabledevice.CheckCodeResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.enable.EnableService
import javax.inject.Inject

class CheckCodeUseCaseImpl @Inject constructor(
    private val enableDeviceRepository: EnableService
) : CheckCodeUseCase {
    override suspend fun run(code: CheckCodeRequest): ApiResponse<CheckCodeResponse> {

        val response = enableDeviceRepository.checkCode(code)

        return response.safeExecute()
    }
}