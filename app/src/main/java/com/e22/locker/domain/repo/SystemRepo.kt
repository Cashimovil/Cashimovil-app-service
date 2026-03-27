package com.e22.locker.domain.repo

import android.content.Context

interface SystemRepo {
    fun executeRootCommand(command: String): Boolean

    fun toggleWiFi(context: Context)

    fun setAirplaneMode(enable: Boolean): Boolean

    fun isDeviceRooted(): Boolean

    fun isWifiEnabled(): Boolean

    fun isMobileDataEnabled(): Boolean

    fun toggleMobileData()

    fun openSettings(context: Context)

}