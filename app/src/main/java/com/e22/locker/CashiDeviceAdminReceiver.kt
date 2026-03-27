package com.e22.locker

import android.Manifest
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.app.admin.FactoryResetProtectionPolicy
import android.app.admin.SystemUpdatePolicy
import android.content.ComponentName
import android.content.Context
import android.content.Context.DEVICE_POLICY_SERVICE
import android.content.Intent
import android.os.UserManager
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.Log
import com.e22.locker.domain.usecase.enable.EnableDeviceUseCaseImpl
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCaseImpl
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CashiDeviceAdminReceiver : DeviceAdminReceiver() {

    private lateinit var devicePolicyManager: DevicePolicyManager
    lateinit var getAppSignatureUseCase: GetDeviceImeiUseCaseImpl
    lateinit var enableDeviceUseCase: EnableDeviceUseCaseImpl

    private val receiverScope = CoroutineScope(Dispatchers.Main)
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            DevicePolicyManager.ACTION_PROVISIONING_SUCCESSFUL -> {
                Log.d("DPC", "Provisioning exitoso")
                setPolicies(context, true, true)
            }

            ACTION_PROFILE_PROVISIONING_COMPLETE -> {
                Log.d("DPC", "Disparado onReceive con action ${intent.action}")
                setPolicies(context, true)
            }
        }
    }

    fun setPolicies(context: Context, isFromQr: Boolean, complete: Boolean = false) {

        if (isFromQr) {
            println("Llamado desde QR")
        }

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            CashiDeviceAdminReceiverEntryPoint::class.java
        )

        getAppSignatureUseCase = entryPoint.getAppSignatureUseCase()
        enableDeviceUseCase = entryPoint.enableDeviceUseCase()

        val componentName = ComponentName(context, CashiDeviceAdminReceiver::class.java)
        devicePolicyManager = context.getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager

        if (devicePolicyManager.isDeviceOwnerApp(context.packageName)) {
            // This app is set up as the device owner. Show the main features.
            Log.d("RECEIVER", "The app is the device owner.")

            var imei1: String = ""
            var imei2: String = ""
            if (!isFromQr) {
                // Launch a coroutine to call the suspend function
                receiverScope.launch {
                    try {

                        val telephonyManager =
                            context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                        imei1 = telephonyManager.getImei(0)
                        imei2 = telephonyManager.getImei(1)

                    } catch (e: Exception) {
                        Log.e("RECEIVER", "Error fetching app signature", e)
                    }
                }
            }

            if (!isFromQr) {
                receiverScope.launch {
                    try {
                        val written = getAppSignatureUseCase.run(context, imei1, imei2)

                        Log.d("RECEIVER", "App Signature: $written $imei1 $imei2")
                    } catch (e: Exception) {
                        println("No txt file $e")

                    }
                }
            }

            setRestrictions(componentName, isFromQr, context)
            setPermissions(componentName, context)

            try {
                devicePolicyManager.setFactoryResetProtectionPolicy(
                    componentName,
                    FactoryResetProtectionPolicy.Builder()
                        .setFactoryResetProtectionAccounts(listOf("112722528580642833502"))
                        .build()
                )
            } catch (e: Exception) {
                println("$e")
            }


            devicePolicyManager.setSystemUpdatePolicy(
                componentName,
                SystemUpdatePolicy.createAutomaticInstallPolicy()
            )


            /* if (!isFromQr){
                 receiverScope.launch {
                     try {
                         val enabled = enableDeviceUseCase.run(imei1.toString(), imei2) // Call the suspend function
                         Log.d("RECEIVER", "Enabled: $enabled") // Use the app signature here
                     } catch (e: Exception) {
                         Log.e("RECEIVER", "Error fetching app signature", e)
                     }
                 }
             }*/

            val setupComplete = Settings.Secure.getInt(
                context.contentResolver,
                "user_setup_complete", 0
            ) == 1

            if (setupComplete || complete) {
                val intentMain = Intent(context, MainActivity::class.java)
                intentMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intentMain)
            }


        } else {
            // This app is not set up as the device owner. Show instructions.
            Log.d("RECEIVER", "The app is not the device owner.")
        }

    }

    override fun onEnabled(context: Context, intent: Intent) {
        setPolicies(context, false)
    }


    override fun onDisabled(context: Context, intent: Intent) {
        //Toast.makeText(context, "Device admin disabled", Toast.LENGTH_SHORT).show()
    }


    private fun setPermissions(componentName: ComponentName, context: Context) {
        val permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.FOREGROUND_SERVICE,
            Manifest.permission.WAKE_LOCK,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_PHONE_NUMBERS,
            Manifest.permission.BATTERY_STATS,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_STATE,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.CHANGE_NETWORK_STATE,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.INSTALL_PACKAGES,
            Manifest.permission.REQUEST_INSTALL_PACKAGES,
            Manifest.permission.WRITE_SECURE_SETTINGS,
            Manifest.permission.MANAGE_EXTERNAL_STORAGE
        )

        permissions.forEach { permission ->
            devicePolicyManager.setPermissionGrantState(
                componentName,
                context.packageName,
                permission,
                DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED
            )
        }

        devicePolicyManager.setPermissionGrantState(
            componentName,
            context.packageName,
            Manifest.permission.MANAGE_EXTERNAL_STORAGE,
            DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED
        )

    }

    private fun setRestrictions(
        componentName: ComponentName,
        isFromQr: Boolean = true,
        context: Context
    ) {
        devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_ADD_USER)
        devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_USER_SWITCH)
        devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_SAFE_BOOT)
        devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_FACTORY_RESET)


        if (isFromQr) {
            devicePolicyManager.addUserRestriction(
                componentName,
                UserManager.DISALLOW_DEBUGGING_FEATURES
            )
        }

        Log.d("RESTRICTION", "Factory Reset deshabilitado.")
    }
}
