package com.e22.locker.domain.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.domain.usecase.urlpay.UrlPayImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UrlPayViewModel @Inject constructor(
    private val getUrlPayUseCase: UrlPayImpl
) : ViewModel() {


    var errorMessage: ((String) -> Unit)? = null

    fun getUrlpay(idcontrrato: String, success: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                //success.invoke( getUrlPayUseCase.run(idcontrrato)!!.pay_url)
            } catch (ex: Exception) {
                ex.printStackTrace()
                errorMessage?.invoke(ex.message.toString())
            }
        }
    }
}