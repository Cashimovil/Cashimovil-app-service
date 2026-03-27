package com.e22.locker

import android.Manifest
import android.app.Activity.DEVICE_POLICY_SERVICE
import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.app.admin.FactoryResetProtectionPolicy
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.UserManager
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.e22.locker.LockerApp.Companion.context
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.TokenRefresh
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.model.TokenRefreshViewModel
import com.e22.locker.domain.usecase.apk.ApkUpdateUseCase
import com.e22.locker.navigation.AppNavigation
import com.e22.locker.presentation.AppViewModel
import com.e22.locker.screens.clock.ClockViewModel
import com.e22.locker.ui.theme.PhoneLockerTheme
import com.e22.locker.utils.helpers.SecureStorage
import com.e22.locker.utils.toApkRequest
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val tokenRefreshViewModel: TokenRefreshViewModel by viewModels()
    private val clockViewModel: ClockViewModel by viewModels()
    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName

    @Inject
    lateinit var sharedPreferencesManager: SharedPreferencesManager

    @Inject
    lateinit var jwtManager: JwtManager

    @Inject
    lateinit var appUpdateUseCase: ApkUpdateUseCase

    @Inject
    lateinit var secureStorage: SecureStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        clockViewModel.initializeClock()
        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, CashiDeviceAdminReceiver::class.java)

        val serviceClass = CheckPaymentsService::class.java

        if (!isServiceRunning(this, serviceClass)) {
            Log.d("MainActivity", "Service CheckPaymentsService is not running, starting")
            val intent = Intent(this, serviceClass)
            startForegroundService(intent)
        } else {
            Log.d("MainActivity", "Service is already running")

            if (devicePolicyManager.isDeviceOwnerApp(context.packageName)) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        appUpdateUseCase.runVersionCheck(applicationContext.toApkRequest())
                    } catch (e: Exception) {
                        Log.e("LOCKERAPP", "Error al ejecutar runVersionCheck", e)
                    }
                }
            }

        }

        if (intent?.getBooleanExtra("close", false) == true) {
            devicePolicyManager.addUserRestriction(
                adminComponent,
                UserManager.DISALLOW_DEBUGGING_FEATURES
            )
            finish()
        }

        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        registerReceiver(object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                Log.d("LockerApp", "Desbloqueo detectado dinámicamente")
                val serviceIntent = Intent(context, CheckPaymentsService::class.java)

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }
                } catch (e: Exception) {
                }
            }
        }, filter)


        lockComponent(applicationContext, this)

        enableEdgeToEdge()
        setContent {
            PhoneLockerTheme {
                val context: Context = this
                var requiredPermissions = arrayOf(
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
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )

                requiredPermissions += Manifest.permission.MANAGE_EXTERNAL_STORAGE

                LaunchedEffect(true) {
                    requiredPermissions.forEach { permission ->
                        if (ContextCompat.checkSelfPermission(
                                context,
                                permission
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            ActivityCompat.requestPermissions(
                                this@MainActivity,
                                requiredPermissions,
                                0
                            )
                        }
                    }
                }
            }

            val savedJwt = sharedPreferencesManager.getJwtData()
            val viewModel: AppViewModel = hiltViewModel()
            val registerStatus = sharedPreferencesManager.getRegisterStatus()
            val createdPasswordStatus = sharedPreferencesManager.isPasswordCreated()
            if (!savedJwt.email.isNullOrEmpty()) {
                AppNavigation(
                    viewModel = viewModel,
                    startDestination = "home",
                    jwtManager = jwtManager,
                    sharedPreferencesManager = sharedPreferencesManager,
                    securetStorage = secureStorage
                )

                if (!registerStatus) {
                    sharedPreferencesManager.saveRegisterStatus(true)
                    sharedPreferencesManager.setPasswordCreated(true)

                }

                UpdateToken()

            } else {

                if (!registerStatus) {

                    if (devicePolicyManager.isDeviceOwnerApp(context.packageName)) {

                        devicePolicyManager.clearUserRestriction(
                            adminComponent,
                            UserManager.DISALLOW_FACTORY_RESET
                        )



                        AppNavigation(
                            viewModel = viewModel,
                            startDestination = "register_device",
                            jwtManager = jwtManager,
                            sharedPreferencesManager = sharedPreferencesManager,
                            securetStorage = secureStorage
                        )

                    } else {
                        UpdateToken()
                    }


                } else {
                    UpdateToken()
                }
            }


        }

        //Use this method to update policies after a install or restart
        updatePolicies()

        setShowWhenLocked(true)


    }

    private fun updatePolicies() {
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
    }


    private fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in activityManager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    @Composable
    private fun UpdateToken() {

        val refreshTokenState by tokenRefreshViewModel.refreshTokenState.collectAsState()
        val viewModel: AppViewModel = hiltViewModel()

        LaunchedEffect(Unit) {
            tokenRefreshViewModel.getTokenRefresh()
        }

        when (refreshTokenState) {

            is ApiResponse.Loading -> {
                println("Loading refresh token")
            }

            is ApiResponse.Success -> {
                val jwt = (refreshTokenState as ApiResponse.Success<TokenRefresh>).data.accessToken
                sharedPreferencesManager.saveTokenApi(jwt)
                sharedPreferencesManager.saveJwtData(jwtManager.getDataFromJwt((refreshTokenState as ApiResponse.Success<TokenRefresh>).data.accessToken))
                AppNavigation(
                    viewModel = viewModel,
                    startDestination = "home",
                    jwtManager = jwtManager,
                    sharedPreferencesManager = sharedPreferencesManager,
                    securetStorage = secureStorage
                )

            }

            is ApiResponse.Error -> {
                AppNavigation(
                    viewModel = viewModel,
                    startDestination = "login",
                    jwtManager = jwtManager,
                    sharedPreferencesManager = sharedPreferencesManager,
                    securetStorage = secureStorage
                )
                println("Error getting token: ${(refreshTokenState as ApiResponse.Error).message}")
            }

        }

    }

}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PhoneLockerTheme {
        Greeting("Android")
    }
}


private lateinit var devicePolicyManager: DevicePolicyManager
private lateinit var adminComponent: ComponentName

fun lockComponent(context: Context, activity: MainActivity) {

    try {

        devicePolicyManager =
            context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(context, CashiDeviceAdminReceiver::class.java)

        val receivedLock: Boolean? = runBlocking {
            activity.intent?.let {
                if (it.hasExtra("lock")) it.getBooleanExtra("lock", false) else null
            }
        }

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        if (receivedLock != null) {
            if (receivedLock) {

                if (activityManager.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_LOCKED) {
                    val manager =
                        context.getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager

                    if (manager.isDeviceOwnerApp(context.packageName)) {
                        devicePolicyManager.setLockTaskPackages(
                            adminComponent,
                            arrayOf(
                                context.packageName,
                                "com.android.settings",
                                "com.android.systemui"
                            ),
                        )
                        activity.startLockTask()
                    }
                }

            } else {

                //if (activityManager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_LOCKED) {
                activity.stopLockTask()
                //}
            }
        }

    } catch (e: Exception) {
        println("Error enabling admin $e")
    } finally {
        println("Finish lockactivity")
        //activity.finish()
    }

}