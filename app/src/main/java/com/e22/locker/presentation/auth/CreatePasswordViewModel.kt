package com.e22.locker.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.auth.AuthRequest
import com.e22.locker.data.models.auth.AuthResponse
import com.e22.locker.data.models.auth.CreatePassswordResponse
import com.e22.locker.data.models.auth.CreatePasswordRequest
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.auth.CreatePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePasswordViewModel @Inject constructor(
    private val createPasswordUseCase: CreatePasswordUseCase
) : ViewModel(){


    private val _createPasswordResponse = MutableStateFlow<ApiResponse<CreatePassswordResponse>>(ApiResponse.Loading)
    val createPasswordState: StateFlow<ApiResponse<CreatePassswordResponse>> get() = _createPasswordResponse

    fun createPassword(authRequest: CreatePasswordRequest) {
        viewModelScope.launch {
            try {
                _createPasswordResponse.value = ApiResponse.Loading

                val result = createPasswordUseCase.run(authRequest)
                if (result is ApiResponse.Error) {

                    println("Type of message: ${result.message::class}")
                    println("Message: '${result.message}'")

                    _createPasswordResponse.value =
                        ApiResponse.Error(code = result.code, message = result.message)
                } else if (result is ApiResponse.Success) {
                    _createPasswordResponse.value = result
                }

            } catch (e: Exception) {
                println("Error getting login $e")
                _createPasswordResponse.value =
                    ApiResponse.Error(message = "Ocurió un error desconocido, por favor, inténtalo de nuevo más tarde.")
            }
        }
    }


}