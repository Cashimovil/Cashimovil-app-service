package com.e22.locker.components.extra

import com.e22.locker.LockerApplication
import com.e22.locker.R
import com.e22.locker.domain.service.BaseResponse
import org.json.JSONObject
import retrofit2.Response

object ResponseExtrasFunctions {

    fun <T> Response<BaseResponse<T>>.getBody(): T {
        if (!this.isSuccessful) {
            val errorBody = this.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                val json = JSONObject(errorBody)
                val message = json.optString(
                    "message",
                    LockerApplication.context.getString(R.string.error_unknown)
                )
                throw Exception(message)
            } else {
                throw Exception(LockerApplication.context.getString(R.string.error_unknown))
            }
        }

        val response = this.body()
            ?: throw Exception(LockerApplication.context.getString(R.string.error_unknown))

        return response.data
    }
}