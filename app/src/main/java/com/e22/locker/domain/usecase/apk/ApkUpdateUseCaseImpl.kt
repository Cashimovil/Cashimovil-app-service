package com.e22.locker.domain.usecase.apk

import com.e22.locker.data.models.apk.ApkRequest
import com.e22.locker.presentation.apk.ApkUpdateRepository
import javax.inject.Inject

class ApkUpdateUseCaseImpl @Inject constructor(
    private val apkUpdateRepository: ApkUpdateRepository
) : ApkUpdateUseCase {
    override suspend fun runVersionCheck(apkRequest: ApkRequest): Boolean {
        return apkUpdateRepository.checkVersions(apkRequest)
    }
}