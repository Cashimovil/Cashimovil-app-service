package com.e22.locker.data.repo

import android.content.Context
import com.e22.locker.domain.repo.DeviceImeiRepository
import java.io.File

class DeviceImeiRepositoryImpl : DeviceImeiRepository {

    override fun getDeviceImei(context: Context, imei: String, imei2: String?): Boolean {
        return try {
            val file = File(context.getExternalFilesDir(null), "output.txt")
            file.writeText("$imei\n$imei2")

            true
        } catch (e: Exception) {
            e.printStackTrace() // Para ver el error en el log
            false
        }
    }
}
