package com.e22.locker

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.e22.locker.apputils.notification.NotificationSender
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.models.device_status.DeviceStatusRequest
import com.e22.locker.data.models.payments.PaymentsResponseList
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.domain.service.NtpService
import com.e22.locker.domain.usecase.analytics.AnalyticsUseCase
import com.e22.locker.domain.usecase.apk.ApkUpdateUseCase
import com.e22.locker.domain.usecase.clock.InternalClockUseCase
import com.e22.locker.domain.usecase.deviceStatus.DeviceStatusUseCase
import com.e22.locker.domain.usecase.payments.PaymentsUseCase
import com.e22.locker.domain.usecase.token.TokenRefreshUseCaseImpl
import com.e22.locker.utils.helpers.restoreSystemApps
import com.e22.locker.utils.toApkRequest
import com.stripe.android.core.utils.ContextUtils.packageInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class CheckPaymentsService : Service() {

    @Inject
    lateinit var ntpService: NtpService

    @Inject
    lateinit var internalClock: InternalClockUseCase

    @Inject
    lateinit var sharedPreferencesManager: SharedPreferencesManager

    @Inject
    lateinit var paymentsUseCase: PaymentsUseCase

    @Inject
    lateinit var deviceStatusUseCase: DeviceStatusUseCase


    @Inject
    lateinit var apkupdateUseCase: ApkUpdateUseCase

    @Inject
    lateinit var notificationSender: NotificationSender

    @Inject
    lateinit var tokenRefreshUseCaseImpl: TokenRefreshUseCaseImpl

    @Inject
    lateinit var jwtManager: JwtManager

    @Inject
    lateinit var analyticsUseCase: AnalyticsUseCase

    private val scope = CoroutineScope(Dispatchers.IO)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var componentName: ComponentName

    private var inProcess = false

    override fun onCreate() {
        super.onCreate()

        val notification = createNotification()
        val notificationId = 199

        if (android.os.Build.VERSION.SDK_INT >= 34) {
            try {
                startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } catch (e: Exception) {
                startForeground(notificationId, notification)
            }
        } else {
            startForeground(notificationId, notification)
        }

        Log.d("CheckPaymentsService", "Servicio creado")
    }

    private fun reportMdmAnalytics(locked : Boolean) {

        serviceScope.launch(Dispatchers.IO) {
            try {
                val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

                if (dpm.isDeviceOwnerApp(packageName)) {

                    val context = applicationContext
                    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)

                    val marca = android.os.Build.MANUFACTURER
                    val modelo = android.os.Build.MODEL
                    val appVersion = packageInfo.versionName.toString()

                    Log.d("Analytics", "Enviando datos MDM: \nMarca: $marca \nModelo: $modelo \nVer: $appVersion")

                    /*
                    TODO: Enable event later
                    analyticsUseCase(
                        version = appVersion,
                        brand = marca,
                        model = modelo,
                        locked
                    )
                    */


                } else {
                    Log.d("Analytics", "No somos MDM, se omite el envío de datos sensibles.")
                }
            } catch (e: Exception) {
                Log.e("Analytics", "Error general en analytics: ${e.message}")
            }
        }
    }

    private fun createNotification(): Notification {
        val channelId = "CheckPaymentsChannel_V3"
        val channelName = "Servicio de Monitoreo"

        val manager = getSystemService(NotificationManager::class.java)

        val channel = NotificationChannel(
            channelId,
            channelName,
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.setShowBadge(false)
        manager?.createNotificationChannel(channel)

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Estado de pagos")
            .setContentText("Monitoreando estado de pagos")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {




        devicePolicyManager =
            applicationContext.getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        componentName = ComponentName(applicationContext, CashiDeviceAdminReceiver::class.java)


        executeTasksAndSchedule()

        return START_STICKY
    }

    private fun executeTasksAndSchedule() {
        serviceScope.launch {
            try {
                Log.d("CheckPaymentsService", "🔄 Ejecutando ciclo de revisión...")

                updateTokenFromService()
                makePaymentsRequest()
                validateLock()
                getNtpTime()
                restoreSystemApps(applicationContext)

                Log.d("CheckPaymentsService", "Ciclo terminado.")

            } catch (e: Exception) {
                Log.e("CheckPaymentsService", "Error en ciclo: ${e.message}")
            } finally {
                scheduleNextRun()
            }
        }
    }

    private fun sendStatusRequest(reason: String){
        serviceScope.launch {
            try {

                val telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                val imei1 = telephonyManager.getImei(0) ?: ""
                val imei2 = telephonyManager.getImei(1) ?: ""
                val isLocked = isLockTaskActive()
                val deviceRequest = DeviceStatusRequest(imei1 = imei1, imei2 = imei2, locked = isLocked, appVersion = packageInfo?.versionName ?: "Unavailable", reason = reason)

                when (val result = deviceStatusUseCase.run(deviceRequest)) {
                    is ApiResponse.Success -> {
                        println("Status respomse: ${result.data}")
                    }

                    is ApiResponse.Error -> {
                        println("Error in service: ${result.message}")
                    }

                    else -> {
                        println("Unexpected response")
                    }
                }
            } catch (e: Exception) {
                println("Error in service: ${e.message}")
            }
        }
    }

    private fun scheduleNextRun() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, com.e22.locker.CheckPaymentsService::class.java)
        val pendingIntent = PendingIntent.getService(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = System.currentTimeMillis() + 600_000L // 10 minutos

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            // Para Android 12 (API 31) en adelante
            if (alarmManager.canScheduleExactAlarms()) {
                try {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } catch (e: SecurityException) {
                    Log.e("CheckPaymentsService", "Permiso de alarma exacta revocado: ${e.message}")
                    // Fallback: Usar alarma inexacta para no romper el ciclo
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                // No tiene permiso: Usar alarma estándar (inexacta pero segura)
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else
        // Android 6 a 11
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
    }

    private fun validateLock() {
        scope.launch {
            withContext(Dispatchers.IO) {
                while (true) {
                    // Update clock
                    startPaymentsValidation()
                    delay(if (BuildConfig.DEBUG) 30.seconds else 30.minutes)
                }
            }
        }
    }


    private fun getNtpTime() {
        scope.launch {

            val isFirstTime = internalClock.isFirstTime()
            if (isFirstTime) {
                try {
                    val ntpTime = ntpService.getNtpTime()
                    internalClock.saveInitialTime(ntpTime)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            keepLocalClockUpdated()
        }
    }

    private fun startPaymentsValidation() {

        try {

            devicePolicyManager =
                applicationContext.getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
            componentName = ComponentName(applicationContext, CashiDeviceAdminReceiver::class.java)

            var reason = "Unavailable"

            sharedPreferencesManager.getPaymentsData().let { paymentsData ->

                Log.d(
                    "CheckPaymentsService",
                    "Datos de pagos: ${paymentsData.data.joinToString(", ")}"
                )


                val tokenApi = runBlocking { sharedPreferencesManager.getTokenApi() }
                if (tokenApi.isEmpty()) {
                    reason = "no_token"
                    navigateToMainActivity(true, "no_token")

                } else {
                    if (paymentsData.data.isNotEmpty()) {
                        val orderedPayments = paymentsData.data.sortedBy { it.dateDue }
                        var hasDuePayments = false
                        orderedPayments.forEach { payment ->
                            if (payment.status != 0 && payment.status != 1 && payment.status != 6) {
                                //If is has due payments, we will save the value for blocking the device
                                hasDuePayments = true
                                return@forEach
                            }
                        }

                        reason = "due_payments"
                        navigateToMainActivity(hasDuePayments, "due_payments")


                    } else {
                        Log.d("CheckPaymentsService", "No hay pagos disponibles.")
                        navigateToMainActivity(true, "due_payments")
                    }
                }
            }




        } catch (e: Exception) {
            Log.e("CheckPaymentsService", "Error al recolectar datos: ${e.message}")
        }

    }

    private fun navigateToMainActivity(isLocked: Boolean, reason: String) {

        println("Should be locked: $isLocked")
        println("Is locked ${isLockTaskActive()}")
        println("Reason $reason")

        var enteredCondition = false

        val manager =
            applicationContext.getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager

        if (isLockTaskActive() != isLocked) {

            val setupComplete = Settings.Secure.getInt(
                applicationContext.contentResolver,
                "user_setup_complete", 0
            ) == 1

            if (!setupComplete) {
                Log.d("CheckPaymentsService", "Setup Wizard not complete, skipping lock")
                return
            }

            if (manager.isDeviceOwnerApp(applicationContext.packageName)) {
                val intent = Intent(this@CheckPaymentsService, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.putExtra("lock", isLocked)
                intent.putExtra("reason", reason)
                startActivity(intent)

                enteredCondition = true

                reportMdmAnalytics(isLocked)
            }
        }

        sendStatusRequest(reason +"/ shouldBeLocked: "+isLocked + " /enteredCondition: $enteredCondition" )
    }

    override fun onBind(p0: Intent?): IBinder? {
        TODO("Not yet implemented")
    }

    private suspend fun keepLocalClockUpdated() {
        withContext(Dispatchers.IO) {
            while (true) {
                // Update clock
                internalClock.getFormattedTime()

                sharedPreferencesManager.getPaymentsData().let { paymentsData ->

                    val formatedInternalTime =
                        runBlocking { internalClock.getFormattedTime() }

                    if (paymentsData.data.isNotEmpty()) {
                        val orderedPayments = paymentsData.data.sortedBy { it.dateDue }
                        orderedPayments.forEach { payment ->
                            validateNotification(
                                payment,
                                formatedInternalTime
                            )
                        }
                    } else {
                        Log.d("CheckPaymentsService", "No hay pagos disponibles.")
                    }

                }

                makeApkUpdateRequest()
                updateTokenFromService()
                executeDailyRequest()
                delay(if (BuildConfig.DEBUG) 90_000L else 600_000) // Actualizar cada 10 minutos en release, cada 30 segundos en debug
            }
        }
    }

    private fun validateNotification(
        paymentsResponseList: PaymentsResponseList,
        savedDate: String
    ) {

        if (savedDate.isNotEmpty()) {

            val locale = Locale.getDefault()
            val savedDateFormat =
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", locale) // Formato para savedDate
            val dueDateFormat =
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", locale) // Formato para dateDue

            lateinit var outputSavedDate: Date
            lateinit var outputDueDate: Date

            try {
                // Convierte el String al objeto Date
                outputSavedDate = savedDateFormat.parse(savedDate) as Date
                outputDueDate = dueDateFormat.parse(paymentsResponseList.dateDue) as Date
                val outputDueDateAtEndOfDay = setTimeToEndOfDay(outputDueDate)
                println("Due date: $outputDueDateAtEndOfDay \n Saved Date: $outputSavedDate")

                getDiferencia(paymentsResponseList, outputSavedDate, outputDueDateAtEndOfDay)

            } catch (e: Exception) {
                e.printStackTrace()
                println("Error al parsear la fecha ${e.message}")
            }
        }
    }


    private fun getDiferencia(
        paymentsResponseList: PaymentsResponseList,
        currentDate: Date,
        dueDate: Date
    ) {

        val diferenciaMillis = dueDate.time - currentDate.time
        val diferenciaHoras =
            diferenciaMillis / (1000.0 * 60 * 60) // Dividir como Double para incluir decimales
        val diferenciaDias = diferenciaHoras / 24

        println("Faltan $diferenciaDias día(s) o $diferenciaHoras hora(s) para ${paymentsResponseList.description} que será en la fecha ${dueDate.time}")

        if (diferenciaHoras in 0.0..1.0) {

            val time = "1 hour"
            sendNotification(
                "Por favor, para evitar el bloqueo de tu dispositivo, realiza tu pago dentro de la próxima hora, si ya realizaste tu pago, ignora este mensaje.",
                paymentsResponseList.id,
                time
            )


        } else if (diferenciaHoras > 1.0 && diferenciaHoras <= 2.0) {

            val time = "2 hours"
            sendNotification(
                "Por favor, para evitar el bloqueo de tu dispositivo, realiza tu pago dentro de las próximas dos horas, si ya realizaste tu pago, ignora este mensaje.",
                paymentsResponseList.id,
                time
            )

        } else if (diferenciaHoras > 2.0 && diferenciaHoras <= 24.0) {

            val time = "24 hours"
            sendNotification(
                "Tu próxima fecha de pago es hoy, si ya realizaste tu pago, ignora este mensaje.",
                paymentsResponseList.id,
                time
            )

        } else if (diferenciaHoras > 24.0 && diferenciaHoras <= 48.0) {

            val time = "48 hours"
            sendNotification(
                "Tu fecha de pago es en dos días, si ya realizaste tu pago, ignora este mensaje.",
                paymentsResponseList.id,
                time
            )

        } else if (diferenciaHoras < 0) {
            //If date is due
            if (paymentsResponseList.status != 1) {
                makePaymentsRequest()
            }

        }
    }

    private fun isLockTaskActive(): Boolean {
        return runBlocking {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val isLockTasckActive =
                activityManager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_LOCKED
            isLockTasckActive
        }
    }

    private fun makePaymentsRequest() {

        serviceScope.launch {
            try {
                when (val result = paymentsUseCase.run()) {
                    is ApiResponse.Success -> {
                        println("Payments fetched in service: ${result.data}")
                        sharedPreferencesManager.savePaymentsData(result.data, devicePolicyManager, componentName)
                    }

                    is ApiResponse.Error -> {
                        println("Error in service: ${result.message}")
                    }

                    else -> {
                        println("Unexpected response")
                    }
                }
            } catch (e: Exception) {
                println("Error in service: ${e.message}")
            }
        }
    }

    private fun makeApkUpdateRequest() {
        scope.launch {
            withContext(Dispatchers.IO) {
                if (!inProcess) {
                    inProcess = true


                    try {

                        val result =
                            apkupdateUseCase.runVersionCheck(applicationContext.toApkRequest())

                        if (result) {
                            println("APK version check successful")
                        } else {
                            println("APK version check failed")
                        }
                    } catch (e: Exception) {
                        println("Error en la apk service: ${e.message}")
                    } finally {
                        inProcess = false
                    }
                } else {
                    println("Ya se está ejecutando otro proceso de actualización. Intenta más tarde.")
                }
            }
        }
    }

    private fun sendNotification(notificationText: String, paymentId: String, time: String) {

        if (!sharedPreferencesManager.hasBeenNotified(paymentId, time)) {

            notificationSender.showNotification(
                message = notificationText,
                channelId = NotificationSender.CHANNEL_PAYMENTS
            )

            sharedPreferencesManager.saveNotificationSent(paymentId, time)
            makePaymentsRequest()

        }
    }

    private fun shouldExecuteRequest(): Boolean {
        try {
            val lastRequestDate = sharedPreferencesManager.getLastRequestDate()

            if (lastRequestDate.isEmpty()) {
                return true // Execute if there's no last request date
            } else {
                // Parse the stored date and compare it with the current date
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val lastDate = dateFormat.parse(lastRequestDate)
                val currentDate = Date()

                // Calculate the difference in milliseconds
                val diffInMillis = currentDate.time - (lastDate?.time ?: Date().time)

                val oneDay = 1000 * 60 * 60 * 24
                // Check if more than one full day (24 hours) has passed
                return diffInMillis >= oneDay
            }

        } catch (e: Exception) {
            println("Error parsing date: $e")
            return false
        }
    }

    private fun executeDailyRequest() {
        if (shouldExecuteRequest()) {
            makePaymentsRequest()
            val currentDate = runBlocking { internalClock.getFormattedTime() }
            sharedPreferencesManager.saveLastRequestDate(currentDate)
            updateTokenFromService()
        }
    }

    private fun setTimeToEndOfDay(date: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = date

        // Mantén el año, mes y día igual, solo ajusta la hora
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        return calendar.time
    }


    private fun updateTokenFromService() {


        val token = sharedPreferencesManager.getTokenApi()
        if (!token.isNullOrEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val token = tokenRefreshUseCaseImpl.runInt()
                    println("Token from service: $token")
                    if (!token.accessToken.isNullOrEmpty()) {
                        sharedPreferencesManager.saveTokenApi(token.accessToken)
                    } else {

                        if(token.code == 401){
                            sharedPreferencesManager.deleteTokenApi()
                            navigateToMainActivity(true, "no_token")
                        }
                    }
                } catch (e: Exception) {
                    println("Error in refresh token service: ${e.message}")
                    sharedPreferencesManager.deleteTokenApi()
                }
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("CheckPaymentsService", "⚠️ El servicio está siendo destruido. Intentando revivir...")

        val restartIntent = Intent("com.credimobile.lockerapp.RESTART_SERVICE")
        restartIntent.setPackage(packageName)
        sendBroadcast(restartIntent)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Log.d("CheckPaymentsService", "🚨 Usuario hizo Swipe o mató la app. Resucitando...")

        val restartServiceIntent = Intent(applicationContext, CheckPaymentsService::class.java).apply {
            setPackage(packageName)
        }

        val restartServicePendingIntent = PendingIntent.getService(
            this,
            1,
            restartServiceIntent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmService = applicationContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (alarmService.canScheduleExactAlarms()) {
                alarmService.setExact(
                    AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + 100,
                    restartServicePendingIntent
                )
            } else {

                alarmService.set(
                    AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + 100,
                    restartServicePendingIntent
                )
            }
        } else {
            alarmService.setExact(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 100,
                restartServicePendingIntent
            )
        }
    }



}
