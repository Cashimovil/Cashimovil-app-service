package com.e22.locker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.AuthResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.auth.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _loginResponse = MutableStateFlow<ApiResponse<AuthResponse>>(ApiResponse.Loading)
    val loginState: StateFlow<ApiResponse<AuthResponse>> get() = _loginResponse

    fun login(authRequest: AuthRequest) {
        viewModelScope.launch {
            try {
                _loginResponse.value = ApiResponse.Loading

                val result = loginUseCase.run(authRequest)
                if (result is ApiResponse.Error) {

                    println("Type of message: ${result.message::class}")
                    println("Message: '${result.message}'")

                    _loginResponse.value =
                        ApiResponse.Error(code = result.code, message = result.message)
                } else if (result is ApiResponse.Success) {
                    _loginResponse.value = result
                }

            } catch (e: Exception) {
                println("Error getting login $e")
                _loginResponse.value =
                    ApiResponse.Error(message = "Ocurió un error desconocido, por favor, inténtalo de nuevo más tarde.")
            }
        }
    }
}