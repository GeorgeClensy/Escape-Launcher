package com.geecee.escapelauncher.feature.newwidgets.options

import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.domain.repository.settings.AppearanceRepository
import com.geecee.escapelauncher.core.domain.repository.settings.ClockRepository
import com.geecee.escapelauncher.core.domain.repository.settings.ScreenTimeSettingsRepository
import com.geecee.escapelauncher.core.domain.repository.settings.WidgetSettingsRepository
import com.geecee.escapelauncher.feature.newwidgets.WidgetHostManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class WidgetOptionsViewModel @Inject constructor(
    private val widgetSettingsRepository: WidgetSettingsRepository,
    appearanceRepository: AppearanceRepository,
    clockRepository: ClockRepository,
    screenTimeSettingsRepository: ScreenTimeSettingsRepository,
    val widgetHostManager: WidgetHostManager
) : ViewModel() {
    val widgetOffset = widgetSettingsRepository.widgetOffset
    fun setWidgetOffset(value: Float) {
        viewModelScope.launch {
            widgetSettingsRepository.setWidgetOffset(value)
        }
    }

    val widgetHeight = widgetSettingsRepository.widgetHeight
    fun setWidgetHeight(value: Float) {
        viewModelScope.launch {
            widgetSettingsRepository.setWidgetHeight(value)
        }
    }

    val widgetWidth = widgetSettingsRepository.widgetWidth
    fun setWidgetWidth(value: Float) {
        viewModelScope.launch {
            widgetSettingsRepository.setWidgetWidth(value)
        }
    }

    val widgetId = widgetSettingsRepository.widgetId

    fun setWidgetId(id: Int) {
        viewModelScope.launch {
            widgetSettingsRepository.setWidgetId(id)
        }
    }

    val homeAlignment = appearanceRepository.homeAlignment.map { alignment ->
        when (alignment) {
            "Left" -> Alignment.Start
            "Center" -> Alignment.CenterHorizontally
            else -> Alignment.End
        }
    }
    val showWallpaper = appearanceRepository.showWallpaper
    val showClock = clockRepository.showClock
    val bigClock = clockRepository.bigClock
    val showDate = clockRepository.showDate
    val showScreenTimeHome = screenTimeSettingsRepository.showScreenTimeHome
    val showScreenTimeApp = screenTimeSettingsRepository.showScreenTimeApp
}
