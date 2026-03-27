package com.e22.locker.domain.usecase.clock

import android.os.SystemClock
import com.e22.locker.components.extra.SharedPreferencesManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

class InternalClockUseCaseImpl @Inject constructor(
    private val sharedPreferencesManager: SharedPreferencesManager
) : InternalClockUseCase {

    override suspend fun saveInitialTime(ntpTime: Long) {
        sharedPreferencesManager.saveInitialTime(
            ntpTime,
            SystemClock.elapsedRealtime()
        )
        sharedPreferencesManager.updateFirstTime(false)
    }

    override suspend fun getCurrentTime(): Long {
        val ntpStartTime = sharedPreferencesManager.getNtpStartTime()
        val elapsedRealtimeStart = sharedPreferencesManager.getElapsedRealTime()

        if (ntpStartTime == 0L || elapsedRealtimeStart == 0L) {
            return 0L
        }

        val elapsedTime = SystemClock.elapsedRealtime() - elapsedRealtimeStart
        return ntpStartTime + elapsedTime
    }

    override suspend fun getFormattedTime(): String {
        val currentTime = getCurrentTime()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("GMT-6")
        return dateFormat.format(Date(currentTime))
    }

    override suspend fun isFirstTime(): Boolean {
        return sharedPreferencesManager.isFirstTime()
    }

}