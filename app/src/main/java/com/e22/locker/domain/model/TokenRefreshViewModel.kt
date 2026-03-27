package com.e22.locker.domain.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.TokenRefresh
import com.e22.locker.data.models.auth.LoginErrorResponse
import com.e22.locker.domain.usecase.token.TokenRefreshUseCase
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TokenRefreshViewModel @Inject constructor(
    private val tokenRefreshUseCase: TokenRefreshUseCase,
    private val sharedPreferencesManager: SharedPreferencesManager
) : ViewModel() {


    private val _refreshTokenResponse =
        MutableStateFlow<ApiResponse<TokenRefresh>>(ApiResponse.Loading)
    val refreshTokenState: StateFlow<ApiResponse<TokenRefresh>> get() = _refreshTokenResponse

    fun getTokenRefresh() {
        viewModelScope.launch {
            try {
                _refreshTokenResponse.value = ApiResponse.Loading
                val result = tokenRefreshUseCase.run()
                if (result is ApiResponse.Error) {
                    val errorMessage = result.message
                    val errorModel = Gson().fromJson(errorMessage, LoginErrorResponse::class.java)
                    _refreshTokenResponse.value = ApiResponse.Error(result.code, errorModel.message)
                } else if (result is ApiResponse.Success) {
                    _refreshTokenResponse.value = result
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
                _refreshTokenResponse.value = ApiResponse.Error(1, ex.message.toString())
            }
        }
    }
}