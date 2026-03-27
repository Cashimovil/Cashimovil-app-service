package com.e22.locker.presentation.stripe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.stripe.PaymentSessionResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.stripe.StripeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StripeViewModel @Inject constructor(
    private val stripeUseCase: StripeUseCase
) : ViewModel() {

    private val _webViewResponse =
        MutableStateFlow<ApiResponse<PaymentSessionResponse>>(ApiResponse.Loading)
    val webViewState: StateFlow<ApiResponse<PaymentSessionResponse>> get() = _webViewResponse

    fun getPaymentWebView(paymentId: String) {
        viewModelScope.launch {

            try {
                _webViewResponse.value = ApiResponse.Loading
                val result = stripeUseCase.runWebView(paymentId)
                if (result is ApiResponse.Error) {
                    val errorMessage = result.message
                    _webViewResponse.value = ApiResponse.Error(message = errorMessage)
                } else if (result is ApiResponse.Success) {
                    val succesResponse = result.data
                    _webViewResponse.value = result
                }
            } catch (e: Exception) {
                _webViewResponse.value = ApiResponse.Error(message = e.message.toString())
            }

        }
    }

    fun resetWebViewState() {
        _webViewResponse.value = ApiResponse.Loading
    }

}