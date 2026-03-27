package com.e22.locker.data.models.auth

data class CreatePasswordRequest(
    val email: String,
    val password: String,
    val confirmPassword: String
)
