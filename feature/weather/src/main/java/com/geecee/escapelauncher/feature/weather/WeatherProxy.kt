package com.geecee.escapelauncher.feature.weather

import android.content.Context

interface WeatherProxy {
    fun getWeather(context: Context, useFahrenheit: Boolean, callback: (String) -> Unit)
}