package com.e22.locker

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle

class GetProvisioningModeActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setProvisioningMode()
    }

    private fun setProvisioningMode() {
        val result = Intent().apply {

            putExtra(
                DevicePolicyManager.EXTRA_PROVISIONING_MODE,
                DevicePolicyManager.PROVISIONING_MODE_FULLY_MANAGED_DEVICE
            )


            putExtra(
                DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                ComponentName(
                    this@GetProvisioningModeActivity,
                    CashiDeviceAdminReceiver::class.java
                )
            )
        }
        setResult(RESULT_OK, result)
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}
