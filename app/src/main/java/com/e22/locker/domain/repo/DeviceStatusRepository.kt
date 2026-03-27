package com.e22.locker.domain.repo

import com.e22.locker.data.models.device_status.DeviceStatusRequest
import com.e22.locker.data.models.device_status.DeviceStatusResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.api.utils.safeExecute
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.device_status.DeviceStatusService
import com.e22.locker.domain.service.payments.PaymentsService
import javax.inject.Inject

class DeviceStatusRepository @Inject constructor(
    private val apiService: DeviceStatusService
) {

    suspend fun updateDevice(deviceStatusRequest: DeviceStatusRequest): ApiResponse<DeviceStatusResponse> {
        return try {
            return apiService.updateDevice(deviceStatusRequest).safeExecute()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Error fetching payments")
        }
    }

}