package com.e22.locker.data.models.apk

data class ApkResponse(
    val data: VersionInfo
)

data class VersionInfo(
    val appName: String?,
    val packageName: String?,
    val versionName: String?,
    val versionCode: String?,
    val createdAt: String?,
    val isUpdateAvailable: Boolean? = false,
)
