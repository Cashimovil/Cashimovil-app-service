package com.e22.locker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class UpdateReceiver : BroadcastReceiver() {

    //@Inject
    //lateinit var notificationSender: NotificationSender

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {

            Log.d("UpdateReceiver", "App updated, service will start")
            val i = Intent(context, CheckPaymentsService::class.java)
            context.startForegroundService(i)

            //notificationSender.showNotification(
            //    message = "La app de Cashimovil fue actualizada",
            //   channelId = NotificationSender.CHANNEL_GENERAL
            //)

        }

    }

}