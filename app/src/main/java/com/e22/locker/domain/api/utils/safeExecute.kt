package com.e22.locker.domain.api.utils

import com.e22.locker.domain.model.ApiResponse
import retrofit2.Response

fun <T : Any> Response<T>.safeExecute(): ApiResponse<T> {
    return try {
        if (this.isSuccessful) {
            this.body().let { ApiResponse.Success(it as T) }
        } else {
            this.errorBody()?.string()
                .let { ApiResponse.Error(message = it.toString()) } // Cierra el cuerpo en caso de error
        }

    } catch (e: Exception) {
        ApiResponse.Error(0, "Uknown error")
    }
}
