package com.e22.locker.domain.model.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.payments.OxxoPayCreateRequest
import com.e22.locker.data.models.payments.OxxoPayCreateResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.payments.CreateOxxoPaymentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OxxoPaymentsViewModel @Inject constructor(
    private val createOxxoPaymentUseCase: CreateOxxoPaymentUseCase
) : ViewModel() {

    private val _oxxoPaymentData =
        MutableStateFlow<ApiResponse<OxxoPayCreateResponse>>(ApiResponse.Loading)
    val oxxoPaymentDataState: StateFlow<ApiResponse<OxxoPayCreateResponse>> = _oxxoPaymentData

    fun createPayment(createPayOxxoPayCreateRequest: OxxoPayCreateRequest) {
        viewModelScope.launch {
            try {
                _oxxoPaymentData.value = ApiResponse.Loading
                val result = createOxxoPaymentUseCase.run(createPayOxxoPayCreateRequest)
                if (result is ApiResponse.Error) {
                    val errorMessage = result.message
                    _oxxoPaymentData.value = ApiResponse.Error(result.code, errorMessage)
                } else if (result is ApiResponse.Success) {
                    _oxxoPaymentData.value = result
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
                _oxxoPaymentData.value = ApiResponse.Error(1, ex.message.toString())
            }
        }
    }

}