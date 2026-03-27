package com.e22.locker.data.models.device_status

data class DeviceStatusResponse(

    val previousState : String,
    val currentState : String,
    val success : Boolean
)
