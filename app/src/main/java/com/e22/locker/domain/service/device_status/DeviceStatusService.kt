package com.e22.locker.domain.service.device_status


import com.e22.locker.data.models.device_status.DeviceStatusRequest
import com.e22.locker.data.models.device_status.DeviceStatusResponse
import com.e22.locker.data.models.payments.PaymentResponse
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface DeviceStatusService {

    @POST("/api/device-status/update")
    suspend fun updateDevice(
        @Body deviceStatusRequest: DeviceStatusRequest
    ): Response<DeviceStatusResponse>

}