package com.e22.locker.domain.usecase.clock

interface InternalClockUseCase {

    suspend fun saveInitialTime(ntpTime: Long)
    suspend fun getCurrentTime(): Long
    suspend fun getFormattedTime(): String
    suspend fun isFirstTime(): Boolean
}