package com.e22.locker.domain.model

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>() // Estado de carga
    data class Success<out T>(val data: T) : UiState<T>() // Estado de éxito con datos
    data class Error(val message: String) : UiState<Nothing>() // Estado de error con mensaje
}
