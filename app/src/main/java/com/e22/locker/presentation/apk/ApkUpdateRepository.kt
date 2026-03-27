package com.e22.locker.presentation.apk

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import com.e22.locker.ApkInstallReceiver
import com.e22.locker.apputils.notification.NotificationSender
import com.e22.locker.data.models.apk.ApkRequest
import com.e22.locker.domain.service.apk.ApkUpdateService
import kotlinx.coroutines.runBlocking
import java.io.File
import javax.inject.Inject

class ApkUpdateRepository @Inject constructor(
    private val apkUpdateService: ApkUpdateService,
    val context: Context,
    val notificationSender: NotificationSender
) {

    fun checkVersions(apkRequest: ApkRequest): Boolean {

        return runBlocking {
            try {

                val response = apkUpdateService.checkVersions(apkRequest)
                val headers = response.headers()
                if (headers["Content-Type"] == "application/vnd.android.package-archive") {

                    //If the response is an apk file
                    response.body()?.byteStream()?.let { inputStream ->
                        val fileName = headers["Content-Disposition"]
                            ?.split("filename=")
                            ?.getOrNull(1)
                            ?.trim()
                            ?.removeSurrounding("\"") ?: "com.e22.locker.apk"

                        val file = File(context.getExternalFilesDir(null), fileName)

                        // Guardamos el archivo APK en el almacenamiento local
                        file.outputStream().use { outputStream ->
                            inputStream.copyTo(outputStream)
                        }
                        installApk(context, file)
                        return@runBlocking true
                    }
                } else {

                    //If the response is a json string
                    val responseBody = response.body()
                    return@runBlocking false

                }

                return@runBlocking false

            } catch (e: Exception) {
                println("Error en la solicitud: ${e.message}")
                return@runBlocking false // Error en la solicitud
            }
        }

    }

    private fun installApk(context: Context, file: File) {
        if (!file.exists()) {
            println("APK no encontrado para instalación.")
            return
        }

        try {
            val packageInstaller = context.packageManager.packageInstaller
            val params =
                PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(context.packageName)

            val sessionId = packageInstaller.createSession(params)
            val session = packageInstaller.openSession(sessionId)

            file.inputStream().use { fis ->
                session.openWrite(context.packageName, 0, -1).use { out ->
                    fis.copyTo(out)
                    session.fsync(out)
                }
            }

            val intent = Intent(context, ApkInstallReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                sessionId,
                intent,
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            /*notificationSender.showNotification(
                message = "Actualizando la app de Cashimovil",
                channelId = NotificationSender.CHANNEL_GENERAL
            )*/

            session.commit(pendingIntent.intentSender)

            file.delete()
        } catch (e: Exception) {
            println("Error instalando APK: ${e.message}")
        }
    }


}