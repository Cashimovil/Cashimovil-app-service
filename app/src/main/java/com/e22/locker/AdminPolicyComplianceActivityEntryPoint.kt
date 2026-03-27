package com.e22.locker

import com.e22.locker.domain.usecase.enable.EnableDeviceUseCaseImpl
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCaseImpl
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AdminPolicyComplianceActivityEntryPoint {
    fun getAppSignatureUseCase(): GetDeviceImeiUseCaseImpl
    fun enableDeviceUseCase(): EnableDeviceUseCaseImpl
}