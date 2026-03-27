package com.e22.locker


import android.app.Activity
import android.os.Bundle

class ProvisioningSuccessActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Toast.makeText(this, "✅ Provisioning completado exitosamente", Toast.LENGTH_LONG).show()
        finish()

    }
}
