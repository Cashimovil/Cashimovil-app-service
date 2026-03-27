package com.e22.locker.data.models.enabledevice

data class EnableDeviceRequest(

    val imei1: String,
    val imei2: String,
    val email: String,
    val password: String

)


data class EnableDeviceResponse(

    val isAppInstalled: Boolean = false
)
