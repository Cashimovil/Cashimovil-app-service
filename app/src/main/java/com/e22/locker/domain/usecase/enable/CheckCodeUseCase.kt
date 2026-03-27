package com.e22.locker.domain.usecase.enable

import com.e22.locker.data.models.enabledevice.CheckCodeRequest
import com.e22.locker.data.models.enabledevice.CheckCodeResponse
import com.e22.locker.domain.model.ApiResponse

interface CheckCodeUseCase {

    suspend fun run(
        code: CheckCodeRequest
    ): ApiResponse<CheckCodeResponse>

}