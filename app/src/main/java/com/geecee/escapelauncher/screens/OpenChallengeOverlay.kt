package com.geecee.escapelauncher.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.ui.composables.OpenChallenge

@Composable
fun OpenChallengeOverlay(
    viewModel: AppLaunchViewModel = hiltViewModel(),
    hapticFeedbackEnabled: Boolean,
    onChallengeOpened: () -> Unit = {}
) {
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
                    overrideChallenge = true
                )
            },
            goBack = {
                viewModel.dismissChallenge()
            })
    }
}
