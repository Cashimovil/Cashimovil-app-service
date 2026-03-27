package com.e22.locker

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.os.Bundle
import android.os.UserManager
import androidx.activity.ComponentActivity
import com.e22.locker.LockerApp.Companion.context

class RemoveDeveloperOptions : ComponentActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val componentName = ComponentName(context, CashiDeviceAdminReceiver::class.java)
        devicePolicyManager = context.getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        disableDeveloperMode(componentName)

    }


    private fun disableDeveloperMode(componentName: ComponentName) {
        if (!BuildConfig.DEBUG) {
            devicePolicyManager.addUserRestriction(
                componentName,
                UserManager.DISALLOW_DEBUGGING_FEATURES
            )
            devicePolicyManager.reboot(componentName)
        }
    }

}