package com.e22.locker.data.models


data class Credit(
    val id: String,
    val credit_id: String,
    val client_id: String? = null,
    val status: Int,
    val createdAt: String? = null,
    val updatedAt: String? = null,


    ) {
    companion object {
        fun default(): Credit {
            return Credit(id = "", credit_id = "", client_id = "", status = 0)
        }


    }
}