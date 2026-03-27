package com.e22.locker.presentation

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.e22.locker.data.models.User
import com.e22.locker.domain.repo.SystemRepo
import com.stripe.android.core.utils.ContextUtils.packageInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val systemRepo: SystemRepo,
    context: Context
) : ViewModel() {

    private val _currentUser: MutableState<User> = mutableStateOf(User.default())

    val currentUser: State<User> get() = _currentUser

    private val _context: MutableState<Context> = mutableStateOf(context)

    private var _wifiEnabled = MutableStateFlow(false)
    val wifiEnabled: StateFlow<Boolean> = _wifiEnabled

    private val _mobileDataEnabled = MutableStateFlow(false)
    val mobileDataEnabled: StateFlow<Boolean> = _mobileDataEnabled


    fun openWifiSettings() {
        return systemRepo.toggleWiFi(_context.value)
    }

    fun openSettings() {
        return systemRepo.openSettings(_context.value)
    }

    fun isWifiEnabled() {
        _wifiEnabled.value = systemRepo.isWifiEnabled()
    }

    fun isMobileDataEnabled() {
        _mobileDataEnabled.value = systemRepo.isMobileDataEnabled()
    }

    fun setAirplaneMode(enable: Boolean): Boolean {
        return systemRepo.setAirplaneMode(enable)
    }

    /*fun isLocationEnabled(): Boolean {
        val locationManager =
            _context.value.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        // Verifica si el GPS o la red están ENCENDIDAS
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }*/

    fun getVersionName(): String {
        return _context.value.packageInfo?.versionName.toString()
    }
}