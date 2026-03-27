package com.e22.locker.domain.usecase.signature

import android.content.Context

interface GetDeviceImeiUseCase {

    suspend fun run(
        context: Context,
        imei: String, imei2: String
    ): Boolean
}