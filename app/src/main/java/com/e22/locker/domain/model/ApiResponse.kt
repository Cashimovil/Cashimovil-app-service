package com.e22.locker.domain.model

sealed class ApiResponse<out T> {
    data object Loading : ApiResponse<Nothing>()
    data class Success<out T : Any>(val data: T) : ApiResponse<T>()
    data class Error(
        val code: Int = 1,
        val message: String
    ) : ApiResponse<Nothing>()
}