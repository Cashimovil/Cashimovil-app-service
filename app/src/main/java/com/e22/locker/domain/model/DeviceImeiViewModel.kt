package com.e22.locker.domain.model

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceImeiViewModel @Inject constructor(
    private val getDeviceImeiUseCase: GetDeviceImeiUseCase
) : ViewModel() {

    // StateFlow para manejar el estado de la firma
    private val _signatureState = MutableStateFlow<Boolean>(false)
    val signatureState: StateFlow<Boolean> = _signatureState

    fun getDeviceImei(context: Context, imei: String, imei2: String) {
        viewModelScope.launch {
            // Ejecuta el use case y actualiza el StateFlow con la firma
            val signature = getDeviceImeiUseCase.run(context, imei, imei2)
            _signatureState.value = signature
        }
    }
}
