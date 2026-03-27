package com.e22.locker.domain.usecase.deviceStatus

import com.e22.locker.data.models.device_status.DeviceStatusRequest
import com.e22.locker.data.models.device_status.DeviceStatusResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.model.ApiResponse

interface DeviceStatusUseCase {

    suspend fun run(request : DeviceStatusRequest): ApiResponse<DeviceStatusResponse>

}