package com.geecee.escapelauncher.feature.settings.mainpage

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.domain.launcher.GetIsDefaultLauncherUseCase
import com.geecee.escapelauncher.core.domain.launcher.SetDefaultLauncherUseCase
import com.geecee.escapelauncher.core.domain.managedprofiles.IsManagedProfileSupportedUseCase
import com.geecee.escapelauncher.core.domain.managedprofiles.ManagedProfileExistsUseCase
import com.geecee.escapelauncher.core.domain.managedprofiles.ManagedProfileType
import com.geecee.escapelauncher.core.domain.repository.AppConfiguration
import com.geecee.escapelauncher.core.domain.repository.android.AppsRepository
import com.geecee.escapelauncher.core.domain.repository.android.SystemActionsRepository
import com.geecee.escapelauncher.core.domain.repository.settings.AppearanceRepository
import com.geecee.escapelauncher.core.domain.repository.settings.ClockRepository
import com.geecee.escapelauncher.core.domain.repository.settings.LauncherBehaviorRepository
import com.geecee.escapelauncher.core.domain.repository.settings.ScreenTimeSettingsRepository
import com.geecee.escapelauncher.core.domain.repository.settings.SearchSettingsRepository
import com.geecee.escapelauncher.core.domain.repository.settings.WeatherSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainSettingsUiState(
    val hapticFeedBackEnabled: Boolean = DefaultSettings.HAPTIC_FEEDBACK,
    val twelveHourClock: Boolean = DefaultSettings.TWELVE_HOUR_CLOCK,
    val showClock: Boolean = DefaultSettings.SHOW_CLOCK,
    val bigClock: Boolean = DefaultSettings.BIG_CLOCK,
    val showDate: Boolean = DefaultSettings.SHOW_DATE,
    val showStatusBar: Boolean = DefaultSettings.SHOW_STATUS_BAR,
    val showScreenTimeHome: Boolean = DefaultSettings.SHOW_SCREEN_TIME_HOME,
    val showWeather: Boolean = DefaultSettings.SHOW_WEATHER,
    val useFahrenheit: Boolean = DefaultSettings.USE_FAHRENHEIT,
    val showScreenTimeApp: Boolean = DefaultSettings.SHOW_SCREEN_TIME_APP,
    val homeAlignment: Int = DefaultSettings.ALIGNMENT_LEFT_INDEX,
    val homeVAlignment: Int = DefaultSettings.ALIGNMENT_CENTER_INDEX,
    val appsAlignment: Int = DefaultSettings.ALIGNMENT_LEFT_INDEX,
    val doubleTapToLock: Boolean = DefaultSettings.DOUBLE_TAP_TO_LOCK,
    val showSearchBox: Boolean = DefaultSettings.SHOW_SEARCH_BOX,
    val searchAutoOpen: Boolean = DefaultSettings.SEARCH_AUTO_OPEN,
    val automaticallyOpenAppsInSearch: Boolean = DefaultSettings.AUTOMATICALLY_OPEN_APPS_IN_SEARCH,
    val hideScreenTimePage: Boolean = DefaultSettings.HIDE_SCREEN_TIME_PAGE,
    val allowAnalytics: Boolean = DefaultSettings.ALLOW_ANALYTICS,
    val isDefaultLauncher: Boolean = false,
    val isScreenLockAccessibilityEnabled: Boolean = false,
    val showHiddenAppsInSearch: Boolean = DefaultSettings.SHOW_HIDDEN_APPS_IN_SEARCH,
    val hidePrivateSpace: Boolean = DefaultSettings.HIDE_PRIVATE_SPACE,
    val openChallengeDuration: Int = DefaultSettings.OPEN_CHALLENGE_DURATION,
    val dayStartHour: Int = DefaultSettings.DAY_START_HOUR,
    val isScreenTimeAccessibilityEnabled: Boolean = false
)

@HiltViewModel
class MainSettingsPageViewModel @Inject constructor(
    appsRepository: AppsRepository,
    private val appearanceRepository: AppearanceRepository,
    private val clockRepository: ClockRepository,
    private val launcherBehaviorRepository: LauncherBehaviorRepository,
    private val searchSettingsRepository: SearchSettingsRepository,
    private val screenTimeSettingsRepository: ScreenTimeSettingsRepository,
    private val weatherSettingsRepository: WeatherSettingsRepository,
    private val getIsDefaultLauncherUseCase: GetIsDefaultLauncherUseCase,
    private val setDefaultLauncherUseCase: SetDefaultLauncherUseCase,
    private val managedProfileExistsUseCase: ManagedProfileExistsUseCase,
    private val isManagedProfileSupportedUseCase: IsManagedProfileSupportedUseCase,
    systemActionsRepository: SystemActionsRepository,
    val appConfiguration: AppConfiguration
) : ViewModel() {

    private val _isDefaultLauncher = MutableStateFlow(false)
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    val uiState: StateFlow<MainSettingsUiState> = combine(
        launcherBehaviorRepository.hapticFeedBackEnabled,
        clockRepository.twelveHourClock,
        clockRepository.showClock,
        clockRepository.bigClock,
        clockRepository.showDate,
        appearanceRepository.showStatusBar,
        screenTimeSettingsRepository.showScreenTimeHome,
        weatherSettingsRepository.showWeather,
        weatherSettingsRepository.useFahrenheit,
        screenTimeSettingsRepository.showScreenTimeApp,
        appearanceRepository.homeAlignment,
        appearanceRepository.homeVAlignment,
        appearanceRepository.appsAlignment,
        launcherBehaviorRepository.doubleTapToLock,
        searchSettingsRepository.showSearchBox,
        searchSettingsRepository.searchAutoOpen,
        searchSettingsRepository.automaticallyOpenAppsInSearch,
        screenTimeSettingsRepository.hideScreenTimePage,
        launcherBehaviorRepository.allowAnalyitics,
        _isDefaultLauncher,
        systemActionsRepository.isScreenLockAccessibilityEnabled,
        searchSettingsRepository.showHiddenAppsInSearch,
        launcherBehaviorRepository.hidePrivateSpace,
        launcherBehaviorRepository.openChallengeDuration,
        screenTimeSettingsRepository.dayStartHour,
        systemActionsRepository.isScreenTimeAccessibilityEnabled
    ) { args: Array<Any?> ->
        MainSettingsUiState(
            hapticFeedBackEnabled = args[0] as Boolean,
            twelveHourClock = args[1] as Boolean,
            showClock = args[2] as Boolean,
            bigClock = args[3] as Boolean,
            showDate = args[4] as Boolean,
            showStatusBar = args[5] as Boolean,
            showScreenTimeHome = args[6] as Boolean,
            showWeather = args[7] as Boolean,
            useFahrenheit = args[8] as Boolean,
            showScreenTimeApp = args[9] as Boolean,
            homeAlignment = when (args[10] as String) {
                "Left" -> 0
                "Center" -> 1
                else -> 2
            },
            homeVAlignment = when (args[11] as String) {
                "Top" -> 0
                "Center" -> 1
                else -> 2
            },
            appsAlignment = when (args[12] as String) {
                "Left" -> 0
                "Center" -> 1
                else -> 2
            },
            doubleTapToLock = args[13] as Boolean,
            showSearchBox = args[14] as Boolean,
            searchAutoOpen = args[15] as Boolean,
            automaticallyOpenAppsInSearch = args[16] as Boolean,
            hideScreenTimePage = args[17] as Boolean,
            allowAnalytics = args[18] as Boolean,
            isDefaultLauncher = args[19] as Boolean,
            isScreenLockAccessibilityEnabled = args[20] as Boolean,
            showHiddenAppsInSearch = args[21] as Boolean,
            hidePrivateSpace = args[22] as Boolean,
            openChallengeDuration = args[23] as Int,
            dayStartHour = args[24] as Int,
            isScreenTimeAccessibilityEnabled = args[25] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainSettingsUiState()
    )

    fun updateLauncherStatus() {
        _isDefaultLauncher.value = getIsDefaultLauncherUseCase()
    }

    fun getPromptDefaultLauncherIntent(): Intent {
        return setDefaultLauncherUseCase()
    }

    fun isPrivateSpaceSupported(): Boolean {
        return isManagedProfileSupportedUseCase(ManagedProfileType.PrivateSpace)
    }

    fun privateSpaceExists(): Boolean {
        return managedProfileExistsUseCase(ManagedProfileType.PrivateSpace)
    }

    init {
        updateLauncherStatus()
    }

    fun setHapticFeedback(value: Boolean) {
        viewModelScope.launch {
            launcherBehaviorRepository.setHapticFeedback(value)
        }
    }

    fun setTwelveHourClock(value: Boolean) {
        viewModelScope.launch {
            clockRepository.setTwelveHourClock(value)
        }
    }

    fun setShowClock(value: Boolean) {
        viewModelScope.launch {
            clockRepository.setShowClock(value)
        }
    }

    fun setBigClock(value: Boolean) {
        viewModelScope.launch {
            clockRepository.setBigClock(value)
        }
    }

    fun setShowDate(value: Boolean) {
        viewModelScope.launch {
            clockRepository.setShowDate(value)
        }
    }

    fun setShowStatusBar(value: Boolean) {
        viewModelScope.launch {
            appearanceRepository.setShowStatusBar(value)
        }
    }

    fun setShowScreenTimeHome(value: Boolean) {
        viewModelScope.launch {
            screenTimeSettingsRepository.setShowScreenTimeHome(value)
        }
    }

    fun setShowWeather(value: Boolean) {
        viewModelScope.launch {
            weatherSettingsRepository.setShowWeather(value)
        }
    }

    fun setUseFahrenheit(value: Boolean) {
        viewModelScope.launch {
            weatherSettingsRepository.setUseFahrenheit(value)
        }
    }

    fun setShowScreenTimeApp(value: Boolean) {
        viewModelScope.launch {
            screenTimeSettingsRepository.setShowScreenTimeApp(value)
        }
    }

    fun setHomeAlignment(index: Int) {
        val value = when (index) {
            0 -> "Left"
            1 -> "Center"
            else -> "Right"
        }
        viewModelScope.launch {
            appearanceRepository.setHomeAlignment(value)
        }
    }

    fun setHomeVAlignment(index: Int) {
        val value = when (index) {
            0 -> "Top"
            1 -> "Center"
            else -> "Bottom"
        }
        viewModelScope.launch {
            appearanceRepository.setHomeVAlignment(value)
        }
    }

    fun setWeatherAppPackage(value: String) {
        viewModelScope.launch {
            weatherSettingsRepository.setWeatherAppPackage(value)
        }
    }

    fun setAppsAlignment(index: Int) {
        val value = when (index) {
            0 -> "Left"
            1 -> "Center"
            else -> "Right"
        }
        viewModelScope.launch {
            appearanceRepository.setAppsAlignment(value)
        }
    }

    fun setDoubleTapToLock(value: Boolean) {
        viewModelScope.launch {
            launcherBehaviorRepository.setDoubleTapToLock(value)
        }
    }

    fun setShowSearchBox(value: Boolean) {
        viewModelScope.launch {
            searchSettingsRepository.setShowSearchBox(value)
            if (!value) {
                launcherBehaviorRepository.setHidePrivateSpace(false)
            }
        }
    }

    fun setSearchAutoOpen(value: Boolean) {
        viewModelScope.launch {
            searchSettingsRepository.setSearchAutoOpen(value)
        }
    }

    fun setAutomaticallyOpenAppsInSearch(value: Boolean) {
        viewModelScope.launch {
            searchSettingsRepository.setAutomaticallyOpenAppsInSearch(value)
        }
    }

    fun setHideScreenTimePage(value: Boolean) {
        viewModelScope.launch {
            screenTimeSettingsRepository.setHideScreenTimePage(value)
        }
    }

    fun setAllowAnalytics(value: Boolean) {
        viewModelScope.launch {
            launcherBehaviorRepository.setAllowAnalytics(value)
        }
    }

    val installedApps = appsRepository.mainUserApps

    fun setShowHiddenAppsInSearch(value: Boolean) {
        viewModelScope.launch {
            searchSettingsRepository.setShowHiddenAppsInSearch(value)
        }
    }

    fun setHidePrivateSpace(value: Boolean) {
        viewModelScope.launch {
            launcherBehaviorRepository.setHidePrivateSpace(value)
        }
    }

    fun setOpenChallengeDuration(seconds: Int) {
        viewModelScope.launch {
            launcherBehaviorRepository.setOpenChallengeDuration(seconds)
        }
    }

    fun setDayStartHour(hour: Int) {
        viewModelScope.launch {
            screenTimeSettingsRepository.setDayStartHour(hour)
        }
    }
}
