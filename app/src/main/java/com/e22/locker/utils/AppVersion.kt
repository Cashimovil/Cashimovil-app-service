package com.e22.locker.utils

import android.content.Context
import com.e22.locker.data.models.apk.ApkRequest
import com.stripe.android.core.utils.ContextUtils.packageInfo

fun Context.toApkRequest(): ApkRequest {
    val info = this.packageInfo
    return ApkRequest(
        packageName = info?.packageName.orEmpty(),
        versionName = info?.longVersionCode ?: 0L
    )
}