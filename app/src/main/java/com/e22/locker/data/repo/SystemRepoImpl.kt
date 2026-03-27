package com.e22.locker.data.repo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.net.wifi.WifiManager
import android.provider.Settings
import android.telephony.TelephonyManager
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.e22.locker.domain.repo.SystemRepo
import java.io.DataOutputStream
import javax.inject.Inject

class SystemRepoImpl @Inject constructor(
    context: Context
) : SystemRepo {

    private val _context: MutableState<Context> = mutableStateOf(context)

    override fun executeRootCommand(command: String): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("$command\n")
            os.writeBytes("exit\n")
            os.flush()
            process.waitFor() == 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun toggleWiFi(context: Context) {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    override fun setAirplaneMode(enable: Boolean): Boolean {
        val mode = if (enable) 1 else 0
        val commands = listOf(
            "settings put global airplane_mode_on $mode",
            "am broadcast -a android.intent.action.AIRPLANE_MODE --ez state $enable"
        )
        return commands.all { command -> executeRootCommand(command) }
    }

    override fun isDeviceRooted(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("exit\n")
            os.flush()
            process.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }

    override fun isWifiEnabled(): Boolean {
        val wifiManager = _context.value.getSystemService(Context.WIFI_SERVICE) as WifiManager
        return wifiManager.isWifiEnabled
    }

    override fun isMobileDataEnabled(): Boolean {
        val telephonyManager =
            _context.value.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        return try {
            // Verificar el estado de los datos móviles
            val isDataEnabled = telephonyManager.isDataEnabled
            isDataEnabled
        } catch (e: Exception) {
            // Si ocurre algún error (por ejemplo, en dispositivos más antiguos o sin permiso), devuelve false
            false
        } catch (e: SecurityException) {
            false
        }
    }

    override fun toggleMobileData() {
        val intent = Intent(Intent.ACTION_CALL)
        intent.data =
            Uri.parse("tel:*1234") // Puedes cambiar el número *911 por cualquier otro número de emergencia.
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        _context.value.startActivity(intent)
    }

    override fun openSettings(context: Context) {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

}