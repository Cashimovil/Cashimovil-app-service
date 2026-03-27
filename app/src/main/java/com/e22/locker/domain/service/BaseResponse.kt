package com.e22.locker.domain.service

import com.google.gson.annotations.SerializedName

open class BaseResponse<T>(
    @SerializedName("pay_url")
    val payUrl: String? = null,

    @SerializedName("data")
    val data: T
)