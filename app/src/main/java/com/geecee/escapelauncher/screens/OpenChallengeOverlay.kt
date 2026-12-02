package com.geecee.escapelauncher.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.ui.composables.OpenChallenge
import com.geecee.escapelauncher.feature.screentime.ScreenTimeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun OpenChallengeOverlay(
    viewModel: AppLaunchViewModel = hiltViewModel(),
    screenTimeViewModel: ScreenTimeViewModel,
    hapticFeedbackEnabled: Boolean,
    onChallengeOpened: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(viewModel.showOpenChallenge.value) {
        if (viewModel.showOpenChallenge.value) {
            keyboardController?.hide()
            focusManager.clearFocus()
            onChallengeOpened()
        }
    }

    AnimatedVisibility(
        visible = viewModel.showOpenChallenge.value, enter = fadeIn(), exit = fadeOut()
    ) {
        OpenChallenge(
            enabled = hapticFeedbackEnabled,
            openApp = {
                viewModel.openApp(
                    app = viewModel.pendingChallengeApp.value,
                    overrideChallenge = true,
                    onAppOpened = {
                        screenTimeViewModel.onAppOpened(it)
                    })
                coroutineScope.launch {
                    delay(1000.milliseconds)
                    viewModel.dismissChallenge()
                }
            },
            goBack = {
                viewModel.dismissChallenge()
            })
    }
}
