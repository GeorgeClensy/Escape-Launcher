package com.geecee.escapelauncher.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.SoftwareKeyboardController
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.ui.composables.TabDisplay
import com.geecee.escapelauncher.core.ui.composables.TabbedScreen
import com.geecee.escapelauncher.core.ui.utils.doHapticFeedBack
import com.geecee.escapelauncher.feature.appslist.AppListItem
import com.geecee.escapelauncher.feature.appslist.AppsList

@Composable
fun AppsListTabScreen(
    scrollState: LazyListState,
    appListItems: List<AppListItem>,
    apps: List<InstalledApp>,
    searchText: String,
    searchExpanded: Boolean,
    showSearchBox: Boolean,
    appsAlignment: Alignment.Horizontal,
    showScreenTimeApp: Boolean,
    showWallpaper: Boolean,
    autoOpenAppInSearch: Boolean,
    onSearchExpandedChanged: (Boolean) -> Unit,
    onSearchTextChanged: (String) -> Unit,
    appsListTabs: List<TabbedScreen?>,
    handleAppClick: (InstalledApp) -> Unit,
    handleAppLongClick: (InstalledApp) -> Unit,
    hapticFeedbackEnabled: Boolean
) {
    val selectedTabIndex = remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current

    // This bit is responsible for closing the keyboard and the search box when you press back
    val isImeVisible = WindowInsets.isImeVisible
    var keyboardWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(isImeVisible, searchExpanded) {
        if (searchExpanded && isImeVisible) {
            keyboardWasVisible = true
        } else if (searchExpanded && keyboardWasVisible) {
            onSearchExpandedChanged(false)
            keyboardWasVisible = false
        } else if (!searchExpanded) {
            keyboardWasVisible = false
        }
    }

    BackHandler(enabled = searchExpanded) {
        onSearchExpandedChanged(false)
    }

    TabDisplay(
        screens = listOf(
            TabbedScreen(
                title = "All Apps", icon = Icons.AutoMirrored.Rounded.List, content = { padding ->
                    AppsList(
                        scrollState = scrollState, padding = padding,
                        onAppOpened = { app ->
                            handleAppClick(app)
                        },
                        onAppLongClick = { app ->
                            handleAppLongClick(app)
                        },
                        appListItems = appListItems,
                        showScreenTimeApp = showScreenTimeApp,
                        appsListAlignment = appsAlignment,
                        showWallpaper = showWallpaper
                    )
                })
        ) + appsListTabs.filterNotNull(),
        selectedTabIndex = selectedTabIndex,
        alignment = appsAlignment,
        showSearch = showSearchBox,
        searchText = searchText,
        searchExpanded = searchExpanded,
        onSearchExpandedChange = {
            onSearchExpandedChanged(it)
            doHapticFeedBack(haptics, hapticFeedbackEnabled)
        },
        onSearchTextChanged = { query: String ->
            onSearchTextChanged(query)
            if (autoOpenAppInSearch && query.length >= 2 && apps.size == 1) {
                handleAppClick(apps.first())
            }
        },
        onSearchDone = { _: String, keyboardController: SoftwareKeyboardController? ->
            if (apps.isNotEmpty()) {
                keyboardController?.hide()
                handleAppClick(apps.first())
            } else {
                doHapticFeedBack(haptics, hapticFeedbackEnabled)
            }
        })
}
