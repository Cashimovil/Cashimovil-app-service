package com.e22.locker.presentation.apk

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.e22.locker.data.models.apk.ApkResponse
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.usecase.apk.ApkUpdateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject


@HiltViewModel
class ApkUpdateViewModel @Inject constructor(
    private val apkUpdateUseCase: ApkUpdateUseCase,
    context: Context
) : ViewModel() {

    private val _context: MutableState<Context> = mutableStateOf(context)
    private val _apkResponse = MutableStateFlow<ApiResponse<ApkResponse>>(ApiResponse.Loading)
    val creditState: StateFlow<ApiResponse<ApkResponse>> get() = _apkResponse

    /*
        fun checkVersion() {

            viewModelScope.launch {
                try {
                    _apkResponse.value = ApiResponse.Loading

                    val result = apkUpdateUseCase.runVersionCheck(
                       _context.toApkRequest()
                    )

                    if (result) {
                        println("APK version check successful")
                    } else {
                        println("APK version check failed")
                    }

                } catch (e: Exception) {
                    println("Error getting apk version $e")
                    _apkResponse.value =
                        ApiResponse.Error(message = "Ocurió un error desconocido, por favor, inténtalo de nuevo más tarde.")
                }

            }
        }

    */
}