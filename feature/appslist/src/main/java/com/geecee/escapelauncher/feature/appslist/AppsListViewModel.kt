package com.geecee.escapelauncher.feature.appslist

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.compose.ui.Alignment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.common.formatScreenTime
import com.geecee.escapelauncher.core.common.getLogicalDate
import com.geecee.escapelauncher.core.domain.repository.db.ScreenTimeRepository
import com.geecee.escapelauncher.core.domain.repository.settings.AppearanceRepository
import com.geecee.escapelauncher.core.domain.repository.settings.ScreenTimeSettingsRepository
import com.geecee.escapelauncher.core.domain.repository.settings.SearchSettingsRepository
import com.geecee.escapelauncher.core.domain.search.SearchAppsResult
import com.geecee.escapelauncher.core.domain.search.SearchAppsUseCase
import com.geecee.escapelauncher.core.domain.securefolder.CanUseSamsungSecureFolderUseCase
import com.geecee.escapelauncher.core.domain.securefolder.LaunchSecureFolderUseCase
import com.geecee.escapelauncher.core.model.InstalledApp
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppListItem(
    val app: InstalledApp,
    val formattedTime: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AppsListViewModel @Inject constructor(
    appearanceRepository: AppearanceRepository,
    searchSettingsRepository: SearchSettingsRepository,
    screenTimeSettingsRepository: ScreenTimeSettingsRepository,
    searchAppsUseCase: SearchAppsUseCase,
    screenTimeRepository: ScreenTimeRepository,
    @ApplicationContext private val context: Context,
    private val canUseSamsungSecureFolderUseCase: CanUseSamsungSecureFolderUseCase,
    val launchSecureFolderUseCase: LaunchSecureFolderUseCase
) : ViewModel() {
    // Settings
    val showScreenTimeApp = screenTimeSettingsRepository.showScreenTimeApp
    val appsAlignment = appearanceRepository.appsAlignment.map { alignment ->
        when (alignment) {
            "Left" -> Alignment.Start
            "Center" -> Alignment.CenterHorizontally
            else -> Alignment.End
        }
    }
    val showSearchBox = searchSettingsRepository.showSearchBox
    val searchAutoOpen = searchSettingsRepository.searchAutoOpen
    val automaticallyOpenAppsInSearch = searchSettingsRepository.automaticallyOpenAppsInSearch
    val hiddenAppsInSearch = searchSettingsRepository.showHiddenAppsInSearch
    val showWallpaper = appearanceRepository.showWallpaper

    // Search
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()
    private val _searchExpanded = MutableStateFlow(false)
    val searchExpanded: StateFlow<Boolean> = _searchExpanded.asStateFlow()

    fun onSearchTextChanged(query: String) {
        if (_searchExpanded.value) {
            _searchText.value = query
        }
    }
    fun onSearchExpandedChanged(expanded: Boolean) {
        _searchExpanded.value = expanded
        if (!_searchExpanded.value) {
            _searchText.value = ""
        }
    }

    // Apps
    val searchResult: StateFlow<SearchAppsResult> =
        searchAppsUseCase(_searchText, hiddenAppsInSearch)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = SearchAppsResult()
            )
    val apps: StateFlow<List<InstalledApp>> = searchResult
        .map { it.apps }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val timeTicksFlow: Flow<Unit> = callbackFlow {
        trySend(Unit)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    private val todayFlow: Flow<String> = combine(
        timeTicksFlow,
        screenTimeSettingsRepository.dayStartHour
    ) { _, dayStartHour ->
        getLogicalDate(System.currentTimeMillis(), dayStartHour)
    }.distinctUntilChanged()

    private val todayUsageMap: Flow<Map<String, Long>> = todayFlow.flatMapLatest { today ->
        screenTimeRepository.getScreenTimeListSortedFlow(today).map { list ->
            list.associate { it.packageName to it.totalTime }
        }
    }

    // Combined UI Model list to avoid LazyColumn recomposition explosion
    val appListItems: StateFlow<List<AppListItem>> = combine(
        apps,
        showScreenTimeApp,
        todayUsageMap
    ) { appsList, showScreenTime, usageMap ->
        appsList.map { app ->
            val formattedTime = if (showScreenTime) {
                val time = usageMap[app.packageName] ?: 0L
                formatScreenTime(time)
            } else {
                null
            }
            AppListItem(
                app = app,
                formattedTime = formattedTime
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Secure folder
    private val _canUseSecureFolder = MutableStateFlow(false)
    val canUseSecureFolder: StateFlow<Boolean> = _canUseSecureFolder.asStateFlow()

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            viewModelScope.launch {
                _canUseSecureFolder.value = canUseSamsungSecureFolderUseCase()
            }
        }
    }
}
