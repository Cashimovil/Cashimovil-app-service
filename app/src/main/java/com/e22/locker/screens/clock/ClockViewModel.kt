package com.e22.locker.screens.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.e22.locker.domain.service.NtpService
import com.e22.locker.domain.usecase.clock.InternalClockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClockViewModel @Inject constructor(
    private val internalClock: InternalClockUseCase,
    private val ntpService: NtpService
) : ViewModel() {

    // Exponer el tiempo actual como un StateFlow
    private val _currentTime = MutableStateFlow("Cargando...")
    val currentTime: StateFlow<String> = _currentTime

    init {
        startClock()
    }

    // Actualizar el reloj en tiempo real
    private fun startClock() {
        viewModelScope.launch {
            while (true) {
                try {
                    _currentTime.value = internalClock.getFormattedTime()
                } catch (e: IllegalStateException) {
                    _currentTime.value = "Error: ${e.message}"
                }
                delay(1000L) // Actualizar cada segundo
            }
        }
    }

    // Inicializar el reloj con la hora NTP
    fun initializeClock() {
        viewModelScope.launch {
            val ntpTime = ntpService.getNtpTime()
            internalClock.saveInitialTime(ntpTime)
        }
    }
}
