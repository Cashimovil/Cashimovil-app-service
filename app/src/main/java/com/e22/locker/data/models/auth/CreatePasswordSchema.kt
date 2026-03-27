package com.e22.locker.data.models.auth

data class CreatePasswordSchema(
    val email: String,
    val password: String,
    val confirmPassword: String
)
