package com.e22.locker.domain.usecase.signature

import android.content.Context
import com.e22.locker.domain.repo.DeviceImeiRepository
import javax.inject.Inject

class GetDeviceImeiUseCaseImpl @Inject constructor(
    private val deviceImeiRepository: DeviceImeiRepository
) : GetDeviceImeiUseCase {

    override suspend fun run(context: Context, imei: String, imei2: String): Boolean {
        return deviceImeiRepository.getDeviceImei(context, imei, imei2)
    }
}