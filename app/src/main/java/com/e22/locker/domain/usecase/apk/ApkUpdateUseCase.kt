package com.e22.locker.domain.usecase.apk

import com.e22.locker.data.models.apk.ApkRequest

interface ApkUpdateUseCase {
    suspend fun runVersionCheck(apkRequest: ApkRequest): Boolean
}