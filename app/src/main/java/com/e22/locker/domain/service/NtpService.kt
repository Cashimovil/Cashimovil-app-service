package com.e22.locker.domain.service

import com.e22.locker.domain.api.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.net.ntp.NTPUDPClient
import org.apache.commons.net.ntp.TimeInfo
import java.net.InetAddress
import java.util.Date
import java.util.TimeZone
import javax.inject.Inject

class NtpService @Inject constructor(@NetworkModule.NtpUrl private val ntpServer: String) {

    suspend fun getNtpTime(): Long = withContext(Dispatchers.IO) {
        try {
            val client = NTPUDPClient()
            client.defaultTimeout = 10000
            val inetAddress = InetAddress.getByName("time.google.com")
            val timeInfo: TimeInfo = client.getTime(inetAddress)
            client.close()

            val utcMillis = timeInfo.returnTime

            // Solo imprime formateado al timezone que quieres
            val date = Date(utcMillis)
            val sdf = java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy")
            sdf.timeZone = TimeZone.getTimeZone("GMT-6")
            println("Hora exacta en CDMX: ${sdf.format(date)}")

            utcMillis

        } catch (e: Exception) {
            e.printStackTrace()
            0L
        }
    }


}
