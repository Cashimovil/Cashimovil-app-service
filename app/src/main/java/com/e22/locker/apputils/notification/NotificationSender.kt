package com.e22.locker.apputils.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.e22.locker.Plancontrar
import com.e22.locker.R
import javax.inject.Inject

class NotificationSender @Inject constructor(
    private val context: Context
) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_PAYMENTS = "cashimovil_avisos"
        const val CHANNEL_GENERAL = "cashimovil_generales"
    }

    private val channels = mapOf(
        CHANNEL_PAYMENTS to ChannelConfig(
            name = "Avisos de Pago",
            importance = NotificationManager.IMPORTANCE_HIGH,
            description = "Notificaciones para recordatorios de pago"
        ),
        CHANNEL_GENERAL to ChannelConfig(
            name = "Notificaciones Generales",
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            description = "Notificaciones generales de la aplicación"
        )
    )

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        channels.forEach { (channelId, config) ->
            val channel = NotificationChannel(
                channelId,
                config.name,
                config.importance
            ).apply {
                description = config.description
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(message: String, channelId: String) {
        val intent = Intent(context, Plancontrar::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Notificación")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)

        val notificationId = System.currentTimeMillis().toInt() // ID único para cada notificación
        notificationManager.notify(notificationId, notificationBuilder.build())
    }

    private data class ChannelConfig(
        val name: String,
        val importance: Int,
        val description: String
    )

}