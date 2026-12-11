package com.geecee.escapelauncher.feature.weather

import android.Manifest
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okio.IOException
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class WeatherImpl @Inject constructor() : WeatherProxy {
    private val client = OkHttpClient()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun getWeather(context: Context, useFahrenheit: Boolean, callback: (String) -> Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->
            Log.d("Weather", "Retrieved Weather Location: $location")

            if (location == null) {
                callback("~~")
                return@addOnSuccessListener
            }

            val unitParam = if (useFahrenheit) "&temperature_unit=fahrenheit" else ""
            val unitSymbol = if (useFahrenheit) "°F" else "°C"
            val url = "https://api.open-meteo.com/v1/forecast?" +
                    "latitude=${location.latitude}&longitude=${location.longitude}&current_weather=true" +
                    unitParam

            scope.launch {
                val result = fetchWeather(url, unitSymbol)
                callback(result)
            }
        }.addOnFailureListener { e ->
            Log.e("Weather", "Failed to get location", e)
            callback("unavailable")
        }
    }

    private suspend fun fetchWeather(url: String, unitSymbol: String): String {
        return try {
            val request = Request.Builder().url(url).build()
            val json = client.newCall(request).awaitBody()
            parseTemperature(json, unitSymbol)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("Weather", "Network request failed", e)
            "~~"
        } catch (e: Exception) {
            Log.e("Weather", "Error parsing weather data", e)
            "~~"
        }
    }

    private fun parseTemperature(json: String, unitSymbol: String): String {
        val obj = JSONObject(json)
        val weather = obj.optJSONObject("current_weather")
        return if (weather != null) {
            val temp = weather.optDouble("temperature", Double.NaN)
            "${temp.toInt()}$unitSymbol"
        } else {
            Log.e("Weather", "Weather data missing in response: $json")
            "No weather data"
        }
    }

    private suspend fun Call.awaitBody(): String = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation {
            cancel()
        }

        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) {
                    continuation.resumeWithException(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    response.use { res ->
                        if (!res.isSuccessful) {
                            throw IOException("Unexpected HTTP code ${res.code}")
                        }
                        val body = res.body.string()
                        if (continuation.isActive) {
                            continuation.resume(body)
                        }
                    }
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        })
    }
}