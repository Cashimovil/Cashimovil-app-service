package com.e22.locker.presentation.credit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.data.models.credits.CreditResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.jwt.CreditUseCase
import com.google.gson.Gson
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreditViewModel @Inject constructor(
    private val creditUseCase: CreditUseCase
) : ViewModel() {

    private val _creditResponse = MutableStateFlow<ApiResponse<CreditResponse>>(ApiResponse.Loading)
    val creditState: StateFlow<ApiResponse<CreditResponse>> get() = _creditResponse

    fun getCredit(idCredit: String) {
        viewModelScope.launch {

            try {
                _creditResponse.value = ApiResponse.Loading
                val result = creditUseCase.run(idCredit)
                if (result is ApiResponse.Error) {
                    val errorMessage = result.message
                    val errorModel = Gson().fromJson(errorMessage, JsonObject::class.java)
                    val messageAsString = Gson().toJson(errorModel.get("message"))
                    _creditResponse.value = ApiResponse.Error(message = messageAsString)
                } else if (result is ApiResponse.Success) {
                    val succesResponse = result.data
                    _creditResponse.value = result
                }
            } catch (e: Exception) {
                _creditResponse.value = ApiResponse.Error(message = e.message.toString())
            }

        }
    }

}