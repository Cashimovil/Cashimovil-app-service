package com.e22.locker.domain.service.enable

import com.e22.locker.data.models.enabledevice.CheckCodeRequest
import com.e22.locker.data.models.enabledevice.CheckCodeResponse
import com.e22.locker.data.models.enabledevice.EnableDeviceRequest
import com.e22.locker.data.models.enabledevice.EnableDeviceResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface EnableService {

    @POST("/api/apk-versions/update-device-status-android")
    suspend fun enableDevice(@Body enableDeviceRequest: EnableDeviceRequest): Response<EnableDeviceResponse>


    @POST("/api/apk-versions/check-code")
    suspend fun checkCode(@Body checkCodeRequest: CheckCodeRequest): Response<CheckCodeResponse>

}