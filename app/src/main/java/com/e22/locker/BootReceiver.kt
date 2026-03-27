package com.e22.locker

import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Context.DEVICE_POLICY_SERVICE
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.QUICKBOOT_POWERON" || intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_USER_PRESENT) {

            val intentService = Intent(context, CheckPaymentsService::class.java)

            try {
                context.startForegroundService(intentService)
            } catch (e: Exception) {
                Log.e("BootReceiver", "Error al arrancar en boot: ${e.message}")
            }

        }
    }
}
