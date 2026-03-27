package com.e22.locker.domain.usecase.deviceStatus

import com.e22.locker.data.models.auth.CreatePassswordResponse
import com.e22.locker.data.models.auth.CreatePasswordRequest
import com.e22.locker.data.models.device_status.DeviceStatusRequest
import com.e22.locker.data.models.device_status.DeviceStatusResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.repo.DeviceStatusRepository
import com.e22.locker.domain.service.AuthService
import com.e22.locker.domain.service.device_status.DeviceStatusService
import com.e22.locker.domain.usecase.auth.CreatePasswordUseCase
import jakarta.inject.Inject

class DeviceStatusUseCaseImpl @Inject constructor(
    private val deviceStatusRepository: DeviceStatusRepository
) : DeviceStatusUseCase {
    override suspend fun run(request: DeviceStatusRequest): ApiResponse<DeviceStatusResponse> {
        return deviceStatusRepository.updateDevice(request)
    }
}