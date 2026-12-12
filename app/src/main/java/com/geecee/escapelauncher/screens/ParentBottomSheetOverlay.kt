package com.geecee.escapelauncher.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import com.geecee.escapelauncher.core.model.AppAction
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.ui.composables.HomeScreenBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentBottomSheetOverlay(
    visible: Boolean,
    app: InstalledApp?,
    actions: List<AppAction>,
    shortcutActions: List<AppAction>,
    onAppOpen: () -> Unit = {},
    onDismiss: () -> Unit
) {
    if (visible) {
        HomeScreenBottomSheet(
            app = app!!,
            actions = actions,
            onDismissRequest = { onDismiss() },
            shortcutActions = shortcutActions,
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
            onAppOpen = {
                onAppOpen()
            }
        )
    }
}
