package com.e22.locker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ServiceRestartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = Intent(context, CheckPaymentsService::class.java)
        context.startForegroundService(serviceIntent)
    }
}