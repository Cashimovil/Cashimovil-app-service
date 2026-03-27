package com.e22.locker

import android.app.Application
import android.content.Context
import android.util.Log
import com.e22.locker.apputils.notification.NotificationSender
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import java.util.logging.Level
import java.util.logging.Logger
import javax.inject.Inject

@HiltAndroidApp
class LockerApp : Application() {

    companion object {

        private lateinit var instance: LockerApp

        val context: Context
            get() = instance.applicationContext

    }

    @Inject
    lateinit var notificationSender: NotificationSender

    override fun onCreate() {
        super.onCreate()
        instance = this

        Log.i("LOCKERAPP", "CASHI Started")


        enableOkHttpLogging()


    }

    private fun enableOkHttpLogging() {
        Logger.getLogger(OkHttpClient::class.java.name).level = Level.FINE
    }
}