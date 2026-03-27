package com.e22.locker.data.models.payments

data class OxxoPayCreateRequest(
    val email: String,
    val phone: String,
    val payment_id: String,
    val name: String
)
