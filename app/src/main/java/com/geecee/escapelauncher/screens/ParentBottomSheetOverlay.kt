package com.geecee.escapelauncher.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.ui.composables.HomeScreenBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentBottomSheetOverlay(
    viewModel: AppOptionsBottomSheetViewModel = hiltViewModel()
) {
    val showBottomSheet by viewModel.showBottomSheet.collectAsState()
    val bottomSheetApp by viewModel.bottomSheetApp.collectAsState()
    val bottomSheetActions by viewModel.bottomSheetActions.collectAsState()
    val shortcutActions by viewModel.shortcutActions.collectAsState()

    if (showBottomSheet && bottomSheetApp != null) {
        HomeScreenBottomSheet(
            app = bottomSheetApp!!,
            actions = bottomSheetActions,
            onDismissRequest = { viewModel.dismiss() },
            shortcutActions = shortcutActions,
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
        )
    }
}
