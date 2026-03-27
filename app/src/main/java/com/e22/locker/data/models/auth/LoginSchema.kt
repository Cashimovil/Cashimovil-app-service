package com.e22.locker.data.models.auth

data class LoginSchema(
    val email: String,
    val password: String,
    val remember: Boolean
)
