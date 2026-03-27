package com.e22.locker.data.models

data class User(
    val id: String,
    val rol_id: String,
    val full_name: String,
    val name: String,
    val last_name: String,
    val email: String,
    val address: String? = null,
    val postal_code: String? = null,
    val city: String? = null,
    val state: String? = null,
    val status: Int,
    val is_blocked: Int,
    val distributor_id: String? = null,
    val rfc: String,
    val curp: String,
    val ine_id: String,
    val created_by: String? = null,
    val updated_by: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val rol: Role? = null,
    val credit: Credit? = null
) {
    companion object {
        fun default(): User {
            return User(
                id = "",
                rol_id = "",
                full_name = "",
                name = "",
                last_name = "",
                email = "",
                status = 0,
                is_blocked = 0,
                rfc = "",
                curp = "",
                ine_id = ""
            )
        }
    }
}
