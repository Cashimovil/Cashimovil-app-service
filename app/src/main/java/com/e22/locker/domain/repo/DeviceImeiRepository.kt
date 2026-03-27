package com.e22.locker.domain.repo

import android.content.Context

interface DeviceImeiRepository {

    fun getDeviceImei(context: Context, imei: String, imei2: String?): Boolean
}