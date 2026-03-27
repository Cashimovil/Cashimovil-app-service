package com.e22.locker.domain.service.apk

import com.e22.locker.data.models.apk.ApkRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApkUpdateService {

    @POST("/api/apk-versions/download")
    suspend fun checkVersions(
        @Body apkRequest: ApkRequest
    ): Response<ResponseBody>

}