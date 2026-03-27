package com.e22.locker.data.models.auth

import com.google.gson.annotations.SerializedName

data class LoginErrorResponse(
    @SerializedName("message")
    val message: String
)
