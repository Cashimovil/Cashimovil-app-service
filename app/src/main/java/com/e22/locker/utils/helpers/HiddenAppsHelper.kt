package com.e22.locker.utils.helpers

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log

fun restoreSystemApps(context: Context) {

    try {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(context, DeviceAdminReceiver::class.java)
        val pm = context.packageManager

        val systemApps = pm.getInstalledPackages(PackageManager.MATCH_SYSTEM_ONLY)

        var restoredCount = 0
        for (pkgInfo in systemApps) {
            try {
                if (dpm.isApplicationHidden(adminComponent, pkgInfo.packageName)) {
                    dpm.setApplicationHidden(adminComponent, pkgInfo.packageName, false)
                    restoredCount++
                }
                dpm.enableSystemApp(adminComponent, pkgInfo.packageName)
            } catch (e: Exception) {
                Log.w("MDM", "No se pudo restaurar ${pkgInfo.packageName}: ${e.message}")
            }
        }

        val countLauncher = dpm.enableSystemApp(adminComponent, Intent(Intent.ACTION_MAIN))
        Log.i("MDM", "Se restauraron $restoredCount apps ocultas y $countLauncher apps de launcher.")
    }catch (e : Exception) {

        Log.e("MDM", "Error al restaurar las aplicaciones del sistema: ${e.message}")
    }

}
