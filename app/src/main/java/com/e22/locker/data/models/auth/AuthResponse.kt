package com.e22.locker.data.models.auth

import com.google.gson.annotations.SerializedName


data class AuthResponse(
    @SerializedName("accessToken")
    val accessToken: String,
    val imei: String
)
