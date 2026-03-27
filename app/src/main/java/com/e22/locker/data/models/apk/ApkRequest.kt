package com.e22.locker.data.models.apk

import com.google.gson.annotations.SerializedName

data class ApkRequest(
    @SerializedName("package_name")
    val packageName: String?,
    @SerializedName("version_name")
    val versionName: Long?
)
