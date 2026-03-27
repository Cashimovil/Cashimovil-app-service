package com.e22.locker.data.models.device_status

import androidx.compose.animation.core.AnimationEndReason
import java.util.Date

data class DeviceStatusRequest(

    val imei1 : String,
    val imei2: String,
    val locked : Boolean,
    val appVersion : String,
    val reason: String


)
