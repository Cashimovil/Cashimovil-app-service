package com.e22.locker.data.models

data class Role(
    val group: String,
    val name: String
) {
    companion object {
        fun default(): Role {
            return Role(group = "", name = "")
        }
    }
}
