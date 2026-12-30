package com.geecee.escapelauncher.feature.newwidgets.options

import android.appwidget.AppWidgetManager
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds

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

    private val _pendingDeletedWidgetId = MutableStateFlow(AppWidgetManager.INVALID_APPWIDGET_ID)
    val pendingDeletedWidgetId: StateFlow<Int> = _pendingDeletedWidgetId.asStateFlow()

    private var pendingDeleteJob: Job? = null

    fun removeWidget(currentWidgetId: Int) {
        if (currentWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        pendingDeleteJob?.cancel()
        if (_pendingDeletedWidgetId.value != AppWidgetManager.INVALID_APPWIDGET_ID &&
            _pendingDeletedWidgetId.value != currentWidgetId
        ) {
            widgetHostManager.deleteWidgetId(_pendingDeletedWidgetId.value)
        }
        _pendingDeletedWidgetId.value = currentWidgetId
        viewModelScope.launch {
            withContext(NonCancellable) {
                widgetSettingsRepository.setWidgetId(AppWidgetManager.INVALID_APPWIDGET_ID)
            }
        }
        pendingDeleteJob = viewModelScope.launch {
            delay(4.seconds)
            widgetHostManager.deleteWidgetId(currentWidgetId)
            _pendingDeletedWidgetId.value = AppWidgetManager.INVALID_APPWIDGET_ID
        }
    }

    fun undoRemoveWidget() {
        val idToRestore = _pendingDeletedWidgetId.value
        if (idToRestore == AppWidgetManager.INVALID_APPWIDGET_ID) return
        pendingDeleteJob?.cancel()
        _pendingDeletedWidgetId.value = AppWidgetManager.INVALID_APPWIDGET_ID
        setWidgetId(idToRestore)
    }

    fun onWidgetConfigured(currentWidgetId: Int, newWidgetId: Int) {
        pendingDeleteJob?.cancel()
        if (currentWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && currentWidgetId != newWidgetId) {
            widgetHostManager.deleteWidgetId(currentWidgetId)
        }
        if (_pendingDeletedWidgetId.value != AppWidgetManager.INVALID_APPWIDGET_ID &&
            _pendingDeletedWidgetId.value != newWidgetId
        ) {
            widgetHostManager.deleteWidgetId(_pendingDeletedWidgetId.value)
        }
        _pendingDeletedWidgetId.value = AppWidgetManager.INVALID_APPWIDGET_ID
        setWidgetId(newWidgetId)
    }

    override fun onCleared() {
        pendingDeleteJob?.cancel()
        if (_pendingDeletedWidgetId.value != AppWidgetManager.INVALID_APPWIDGET_ID) {
            widgetHostManager.deleteWidgetId(_pendingDeletedWidgetId.value)
            _pendingDeletedWidgetId.value = AppWidgetManager.INVALID_APPWIDGET_ID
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
