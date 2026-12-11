package com.geecee.escapelauncher.feature.weather

import android.content.Context
import jakarta.inject.Inject

class WeatherImpl @Inject constructor() : WeatherProxy {
    override fun getWeather(context: Context, useFahrenheit: Boolean, callback: (String) -> Unit) {
        callback("Weather is not available on the FOSS version of the app")
    }
}