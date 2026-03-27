package com.e22.locker.data.models

data class TokenRefresh(
    val accessToken: String
)

data class TokenService(
    val accessToken: String,
    val code : Int
)