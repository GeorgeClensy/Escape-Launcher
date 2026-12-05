package com.geecee.escapelauncher.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.common.hasLocationPermission
import com.geecee.escapelauncher.core.ui.DefaultSettingsUi
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.GlanceWidget
import com.geecee.escapelauncher.feature.weather.WeatherViewModel

@Composable
fun HomeWeatherImpl(
    weatherViewModel: WeatherViewModel = hiltViewModel(LocalActivity.current as ComponentActivity),
    alignment: Alignment.Horizontal? = null,
    color: Color? = null,
    shadow: Boolean? = null
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val showWeather by weatherViewModel.showWeather.collectAsState(initial = DefaultSettings.SHOW_WEATHER)
    val weatherAppPackage by weatherViewModel.weatherAppPackage.collectAsState(initial = DefaultSettings.WEATHER_APP_PACKAGE)
    val defaultAlignment by weatherViewModel.homeAlignment.collectAsState(initial = DefaultSettingsUi.HOME_ALIGNMENT)
    val defaultShadow by weatherViewModel.showWallpaper.collectAsState(initial = false)

    val actualAlignment = alignment ?: defaultAlignment
    val actualShadow = shadow ?: defaultShadow
    val actualColor = color ?: if (actualShadow) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary

    var hasLocationPermission = context.hasLocationPermission()

    // This makes it refresh when permissions are allowed so you don't have to wait 30 min
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasLocationPermission = context.hasLocationPermission()
                if (hasLocationPermission) {
                    weatherViewModel.refreshWeatherIfNeeded()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showWeather && !weatherViewModel.isFoss && hasLocationPermission) {
        AnimatedVisibility(
            weatherViewModel.weatherText.value != "",
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            GlanceWidget(
                text = weatherViewModel.weatherText.value,
                icon = Icons.Rounded.WbSunny,
                iconContentDescription = "Weather",
                shadow = actualShadow,
                homeAlignment = actualAlignment,
                small = true,
                color = actualColor,
                onClick = {
                    if (weatherAppPackage.isNotEmpty()) {
                        //todo: use OpenApp() here so it's tracked

                        val launchIntent =
                            context.packageManager.getLaunchIntentForPackage(
                                weatherAppPackage
                            )
                        launchIntent?.let {
                            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(it)
                        }
                    } else {
                        Toast.makeText(
                            context,
                            resources.getString(R.string.set_weather_app_in_settings),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }
    }
}
