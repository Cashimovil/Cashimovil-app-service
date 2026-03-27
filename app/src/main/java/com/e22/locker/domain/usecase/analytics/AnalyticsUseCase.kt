package com.e22.locker.domain.usecase.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AnalyticsUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke(
        version: String,
        brand: String,
        model: String,
        status: Boolean
    ) {

        val crashlytics = FirebaseCrashlytics.getInstance()


        crashlytics.setCustomKey("app_version", version)
        crashlytics.setCustomKey("device_status", "active")


        val analytics = FirebaseAnalytics.getInstance(context)


        analytics.setUserProperty("device_brand", brand)
        analytics.setUserProperty("device_model", model)

        val bundle = Bundle().apply {
            putBoolean("locked", status)
        }
        analytics.logEvent("mdm_heartbeat", bundle)

        println(" Datos enviados: IMEI seguro en Crashlytics, Hardware en Analytics")
    }
}