package com.geecee.escapelauncher.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.TabDisplay
import com.geecee.escapelauncher.core.ui.composables.TabbedScreen
import com.geecee.escapelauncher.core.ui.utils.doHapticFeedBack
import com.geecee.escapelauncher.feature.appslist.AppListItem
import com.geecee.escapelauncher.feature.appslist.AppsList

private fun isPrivateSpaceQuery(query: String, localizedPrivateSpace: String): Boolean {
    val trimmed = query.trim()
    return trimmed.equals("private space", ignoreCase = true) ||
        trimmed.equals(localizedPrivateSpace, ignoreCase = true)
}

@Composable
fun AppsListTabScreen(
    modifier: Modifier = Modifier,
    scrollState: LazyListState,
    selectedTabIndex: MutableIntState,
    appListItems: List<AppListItem>,
    apps: List<InstalledApp>,
    searchText: String,
    searchExpanded: Boolean,
    showSearchBox: Boolean,
    appsAlignment: Alignment.Horizontal,
    showScreenTimeApp: Boolean,
    showWallpaper: Boolean,
    autoOpenAppInSearch: Boolean,
    isPrivateSpaceAvailable: Boolean,
    effectiveHidePrivateSpace: Boolean,
    onOpenPrivateSpace: () -> Unit,
    onSearchExpandedChanged: (Boolean) -> Unit,
    onSearchTextChanged: (String) -> Unit,
    appsListTabs: List<TabbedScreen?>,
    handleAppClick: (InstalledApp) -> Unit,
    handleAppLongClick: (InstalledApp) -> Unit,
    hapticFeedbackEnabled: Boolean
) {
    val haptics = LocalHapticFeedback.current
    val localizedPrivateSpace = stringResource(R.string.private_space)
    val showOpenPrivateSpaceButton =
        isPrivateSpaceAvailable &&
            effectiveHidePrivateSpace &&
            searchExpanded &&
            isPrivateSpaceQuery(searchText, localizedPrivateSpace)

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
        modifier = modifier,
        screens = listOf(
            TabbedScreen(
                title = "All Apps", icon = Icons.AutoMirrored.Rounded.List, content = { padding ->
                    AppsList(
                        scrollState = scrollState,
                        padding = padding,
                        showOpenPrivateSpaceButton = showOpenPrivateSpaceButton,
                        onOpenPrivateSpace = onOpenPrivateSpace,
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
            val willShowOpenPrivateSpaceButton =
                isPrivateSpaceAvailable &&
                    effectiveHidePrivateSpace &&
                    searchExpanded &&
                    isPrivateSpaceQuery(query, localizedPrivateSpace)
            if (autoOpenAppInSearch && !willShowOpenPrivateSpaceButton && query.length >= 2 && apps.size == 1) {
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
