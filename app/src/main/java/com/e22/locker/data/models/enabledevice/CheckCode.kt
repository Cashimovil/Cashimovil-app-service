package com.e22.locker.data.models.enabledevice

data class CheckCodeRequest(

    val code: String

)


data class CheckCodeResponse(

    val codeValid: Boolean = false
)
