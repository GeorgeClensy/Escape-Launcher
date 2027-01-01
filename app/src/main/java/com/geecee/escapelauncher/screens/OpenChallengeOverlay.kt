package com.geecee.escapelauncher.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.ui.composables.OpenChallenge
import com.geecee.escapelauncher.core.ui.composables.PredictiveBackSurface

@Composable
fun OpenChallengeOverlay(
    visible: Boolean,
    hapticFeedbackEnabled: Boolean,
    durationSeconds: Int = DefaultSettings.OPEN_CHALLENGE_DURATION,
    onChallengeOpened: () -> Unit = {},
    onOpenApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(visible) {
        if (visible) {
            keyboardController?.hide()
            focusManager.clearFocus()
            onChallengeOpened()
        }
    }

    AnimatedVisibility(
        visible = visible, enter = fadeIn(), exit = fadeOut()
    ) {
        PredictiveBackSurface(
            onBack = {
                onDismiss()
            }
        ) {
            OpenChallenge(
                enabled = hapticFeedbackEnabled,
                durationSeconds = durationSeconds,
                openApp = {
                    onOpenApp()
                },
                goBack = {
                    onDismiss()
                }
            )
        }
    }
}
