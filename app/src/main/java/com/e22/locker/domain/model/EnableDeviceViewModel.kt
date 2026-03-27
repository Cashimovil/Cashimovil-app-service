package com.e22.locker.domain.model

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.enabledevice.CheckCodeRequest
import com.e22.locker.data.models.enabledevice.CheckCodeResponse
import com.e22.locker.data.models.enabledevice.EnableDeviceResponse
import com.e22.locker.domain.usecase.enable.CheckCodeUseCase
import com.e22.locker.domain.usecase.enable.EnableDeviceUseCase
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnableDeviceViewModel @Inject constructor(
    private val getDeviceImeiUseCase: GetDeviceImeiUseCase,
    private val enableDeviceUseCase: EnableDeviceUseCase,
    private val checkCodeUseCase: CheckCodeUseCase
) : ViewModel() {

    // StateFlow para manejar el estado de la firma
    private val _signatureState = MutableStateFlow<Boolean>(false)
    val signatureState: StateFlow<Boolean> = _signatureState

    private val _enableDeviceState =
        MutableStateFlow<ApiResponse<EnableDeviceResponse>>(ApiResponse.Loading)
    val enableDeviceState: StateFlow<ApiResponse<EnableDeviceResponse>> = _enableDeviceState

    private val _checkCodeState =
        MutableStateFlow<ApiResponse<CheckCodeResponse>>(ApiResponse.Loading)
    val checkCodeState: StateFlow<ApiResponse<CheckCodeResponse>> = _checkCodeState

    fun getAppSignature(context: Context, imei: String, imei2: String) {
        viewModelScope.launch {
            // Ejecuta el use case y actualiza el StateFlow con la firma
            val signature = getDeviceImeiUseCase.run(context, imei, imei2)
            _signatureState.value = signature
        }
    }

    fun enableDevice(imei: String, imei2: String, user: String, pass: String) {
        viewModelScope.launch {
            try {
                _enableDeviceState.value = ApiResponse.Loading
                val result = enableDeviceUseCase.run(imei, imei2, user, pass)
                if (result is ApiResponse.Error) {
                    val errorMessage = result.message
                    _enableDeviceState.value = ApiResponse.Error(result.code, errorMessage)
                } else if (result is ApiResponse.Success) {
                    _enableDeviceState.value = result
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
                _enableDeviceState.value = ApiResponse.Error(1, ex.message.toString())
            }
        }
    }

    fun checkCode(code: CheckCodeRequest) {
        viewModelScope.launch {
            try {
                _checkCodeState.value = ApiResponse.Loading
                val result = checkCodeUseCase.run(code)
                if (result is ApiResponse.Error) {
                    val errorMessage = result.message
                    _checkCodeState.value = ApiResponse.Error(result.code, errorMessage)
                } else if (result is ApiResponse.Success) {
                    _checkCodeState.value = result
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
                _checkCodeState.value = ApiResponse.Error(1, ex.message.toString())
            }
        }
    }
}
