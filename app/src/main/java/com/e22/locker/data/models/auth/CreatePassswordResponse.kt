package com.e22.locker.data.models.auth

import com.google.gson.annotations.SerializedName

data class CreatePassswordResponse (
    @SerializedName("created_password")
    val createdPassword : Boolean
)