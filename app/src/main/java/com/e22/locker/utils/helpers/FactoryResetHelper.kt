package com.e22.locker.utils.helpers

import android.content.Context
import android.content.Intent
import android.provider.Settings

class FactoryResetHelper {
    companion object {
        fun openSettings(context: Context) {
            val intent = Intent(Settings.ACTION_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}

