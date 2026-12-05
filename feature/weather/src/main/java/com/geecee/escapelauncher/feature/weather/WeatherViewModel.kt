package com.geecee.escapelauncher.feature.weather

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.common.hasLocationPermission
import com.geecee.escapelauncher.core.domain.repository.AppConfiguration
import com.geecee.escapelauncher.core.domain.repository.settings.AppearanceRepository
import com.geecee.escapelauncher.core.domain.repository.settings.WeatherSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class WeatherViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val weatherSettingsRepository: WeatherSettingsRepository,
    private val weatherProxy: WeatherProxy,
    appConfiguration: AppConfiguration,
    appearanceRepository: AppearanceRepository
) : ViewModel() {
    val isFoss = appConfiguration.isFoss
    val showWeather = weatherSettingsRepository.showWeather
    val weatherAppPackage = weatherSettingsRepository.weatherAppPackage
    val showWallpaper = appearanceRepository.showWallpaper
    val homeAlignment = appearanceRepository.homeAlignment.map { alignment ->
        when (alignment) {
            "Left" -> Alignment.Start
            "Center" -> Alignment.CenterHorizontally
            else -> Alignment.End
        }
    }

    val weatherText = mutableStateOf("")
    private val delayTime = 30 * 60 * 1000L // 30 Mins

    init {
        startWeatherRefreshLoop()
    }

    private fun startWeatherRefreshLoop() {
        viewModelScope.launch(Dispatchers.IO) {
            combine(
                weatherSettingsRepository.showWeather,
                weatherSettingsRepository.useFahrenheit
            ) { showWeather, useFahrenheit ->
                showWeather to useFahrenheit
            }.collect { (showWeather, useFahrenheit) ->
                if (showWeather) {
                    fetchWeather(useFahrenheit)
                }
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(timeMillis = delayTime)
                val show = weatherSettingsRepository.showWeather.first()
                val useFahrenheit = weatherSettingsRepository.useFahrenheit.first()
                if (show) {
                    fetchWeather(useFahrenheit)
                }
            }
        }
    }

    private fun fetchWeather(useFahrenheit: Boolean) {
        if (!context.hasLocationPermission()) {
            weatherText.value = ""
            return
        }
        weatherProxy.getWeather(context, useFahrenheit) { result ->
            viewModelScope.launch(Dispatchers.Main) {
                if (!result.contains("error", ignoreCase = true) && !result.contains(
                        "unavailable",
                        ignoreCase = true
                    )
                ) {
                    weatherText.value = result
                } else {
                    weatherText.value = ""
                }
            }
        }
    }

    // Refreshes it if its empty
    fun refreshWeatherIfNeeded() {
        if (weatherText.value.isNotEmpty() || !context.hasLocationPermission()) return
        viewModelScope.launch(Dispatchers.IO) {
            val show = weatherSettingsRepository.showWeather.first()
            val useFahrenheit = weatherSettingsRepository.useFahrenheit.first()
            if (show) fetchWeather(useFahrenheit)
        }
    }
}