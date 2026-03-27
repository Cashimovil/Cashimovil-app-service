package com.e22.locker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.payments.PaymentResponse
import com.e22.locker.data.models.payments.PaymentsPaginationResponse
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.payments.PaymentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val paymentsUseCase: PaymentsUseCase
) : ViewModel() {

    private val _allPaymentsResponse =
        MutableStateFlow<ApiResponse<PaymentsResponse>>(ApiResponse.Loading)
    val allPaymentsState: StateFlow<ApiResponse<PaymentsResponse>> get() = _allPaymentsResponse

    private val _allPaymentsPagResponse =
        MutableStateFlow<ApiResponse<PaymentsPaginationResponse>>(ApiResponse.Loading)
    val allPaymentsPagState: StateFlow<ApiResponse<PaymentsPaginationResponse>> get() = _allPaymentsPagResponse

    private val _paymentByIdResponse =
        MutableStateFlow<ApiResponse<PaymentResponse>>(ApiResponse.Loading)
    val paymentByIdState: StateFlow<ApiResponse<PaymentResponse>> get() = _paymentByIdResponse

    suspend fun getAllPaymentsService(): ApiResponse<PaymentsResponse> {
        return try {
            paymentsUseCase.run()
        } catch (e: Exception) {
            ApiResponse.Error(message = e.message ?: "Unknown error")
        }
    }

    fun getAllPaymentsUi() {

        viewModelScope.launch {

            try {
                _allPaymentsResponse.value = ApiResponse.Loading
                val result = paymentsUseCase.run()

                if (result is ApiResponse.Error) {
                    _allPaymentsResponse.value =
                        ApiResponse.Error(code = result.code, message = result.message)
                } else if (result is ApiResponse.Success) {
                    _allPaymentsResponse.value = result
                }

            } catch (e: Exception) {
                _allPaymentsResponse.value =
                    ApiResponse.Error(message = "Ocurió un error al obtener los pagos, por favor, inténtalo de nuevo más tarde.")
            }
        }
    }

    fun getAllPaymentsWithPagination(limit: Int, skip: Int) {
        viewModelScope.launch {

            try {

                _allPaymentsPagResponse.value = ApiResponse.Loading
                val result = paymentsUseCase.run(limit, skip)

                if (result is ApiResponse.Error) {
                    _allPaymentsPagResponse.value =
                        ApiResponse.Error(code = result.code, message = result.message)
                } else if (result is ApiResponse.Success) {
                    _allPaymentsPagResponse.value = result
                }

            } catch (e: Exception) {
                _allPaymentsPagResponse.value =
                    ApiResponse.Error(message = "Ocurió un error al obtener los pagos, por favor, inténtalo de nuevo más tarde.")
            }
        }
    }

    fun getPaymentById(id: String) {
        viewModelScope.launch {

            try {

                _paymentByIdResponse.value = ApiResponse.Loading
                val result = paymentsUseCase.run(id)

                if (result is ApiResponse.Error) {
                    _paymentByIdResponse.value =
                        ApiResponse.Error(code = result.code, message = result.message)
                } else if (result is ApiResponse.Success) {
                    _paymentByIdResponse.value = result
                }

            } catch (e: Exception) {
                _paymentByIdResponse.value =
                    ApiResponse.Error(message = "Ocurió un error al obtener los pagos, por favor, inténtalo de nuevo más tarde.")
            }
        }
    }



}