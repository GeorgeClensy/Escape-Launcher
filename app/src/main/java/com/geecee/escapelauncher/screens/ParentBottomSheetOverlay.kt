package com.geecee.escapelauncher.screens

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.util.Consumer
import com.geecee.escapelauncher.core.model.AppAction
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.ui.composables.HomeScreenBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentBottomSheetOverlay(
    visible: Boolean,
    app: InstalledApp?,
    actions: List<AppAction>,
    shortcutActions: List<AppAction>,
    useDarkStatusBarIcons: Boolean? = null,
    onAppOpen: () -> Unit = {},
    onDismiss: () -> Unit
) {
    // Stuff so if you go home, it hides the sheet
    val coroutineScope = rememberCoroutineScope()
    val state = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val activity = LocalActivity.current as? ComponentActivity
    val currentHideSheet by rememberUpdatedState {
        if (visible) {
            coroutineScope.launch {
                state.hide()
            }.invokeOnCompletion {
                if (!state.isVisible) {
                    onDismiss()
                }
            }
        }
    }
    DisposableEffect(activity) {
        if (activity == null) return@DisposableEffect onDispose {}

        val listener = Consumer<Intent> { intent ->
            if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
                currentHideSheet()
            }
        }
        activity.addOnNewIntentListener(listener)

        onDispose {
            activity.removeOnNewIntentListener(listener)
        }
    }

    if (visible) {
        HomeScreenBottomSheet(
            app = app!!,
            actions = actions,
            onDismissRequest = { onDismiss() },
            shortcutActions = shortcutActions,
            sheetState = state,
            useDarkStatusBarIcons = useDarkStatusBarIcons,
            onAppOpen = {
                onAppOpen()
            }
        )
    }
}
