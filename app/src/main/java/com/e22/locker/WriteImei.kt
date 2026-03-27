package com.e22.locker

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.Bundle
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import com.e22.locker.LockerApp.Companion.context
import java.io.File

class WriteImei : ComponentActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var imei: String = ""
        var imei2: String = ""

        val telephonyManager =
            context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        imei = telephonyManager.getImei(0)
        imei2 = telephonyManager.getImei(1)

        try {
            val file = File(context.getExternalFilesDir(null), "output.txt")
            file.writeText("$imei\n$imei2")

            true
        } catch (e: Exception) {
            e.printStackTrace() // Para ver el error en el log
            false
        }

    }

}