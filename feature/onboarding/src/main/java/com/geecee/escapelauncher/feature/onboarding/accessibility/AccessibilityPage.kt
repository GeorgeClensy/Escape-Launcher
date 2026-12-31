package com.geecee.escapelauncher.feature.onboarding.accessibility

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsNavigationItem

@Composable
fun AccessibilityPage(
    modifier: Modifier = Modifier,
    viewModel: AccessibilityViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isScreenLockAccessibilityEnabled by viewModel.isScreenLockAccessibilityEnabled.collectAsState(initial = false)
    val isScreenTimeAccessibilityEnabled by viewModel.isScreenTimeAccessibilityEnabled.collectAsState(initial = false)

    val openAccessibilitySettings = {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    Box(
        modifier
            .fillMaxSize()
            .padding(start = 30.dp, end = 30.dp)
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState())
        ) {
            AccessibilitySection(
                title = stringResource(R.string.accessibility_title),
                description = stringResource(R.string.accessibility_description),
                isGranted = isScreenLockAccessibilityEnabled,
                onRequest = {
                    if (!isScreenLockAccessibilityEnabled) {
                        openAccessibilitySettings()
                    }
                }
            )

            Spacer(Modifier.height(30.dp))

            AccessibilitySection(
                title = stringResource(R.string.enhanced_screen_time),
                description = stringResource(
                    if (isScreenTimeAccessibilityEnabled) {
                        R.string.enhanced_screen_time_enabled
                    } else {
                        R.string.enhanced_screen_time_description
                    }
                ),
                isGranted = isScreenTimeAccessibilityEnabled,
                onRequest = {
                    if (!isScreenTimeAccessibilityEnabled) {
                        openAccessibilitySettings()
                    }
                }
            )

            Spacer(Modifier.height(50.dp))
        }
    }
}

@Composable
private fun AccessibilitySection(
    title: String,
    description: String,
    isGranted: Boolean,
    onRequest: () -> Unit
) {
    Text(
        title,
        Modifier,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
        textAlign = TextAlign.Start
    )

    Spacer(Modifier.height(10.dp))

    Text(
        description,
        Modifier,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Start,
        lineHeight = 32.sp
    )

    Spacer(Modifier.height(20.dp))

    SettingsNavigationItem(
        label = if (isGranted) stringResource(R.string.done) else stringResource(R.string.click_to_allow),
        onClick = onRequest,
        diagonalArrow = !isGranted,
        isTopOfGroup = true,
        isBottomOfGroup = true,
        replaceIconWhichCheck = isGranted
    )
}

@Preview
@Composable
fun PrevAccessibilityPage() {
    EscapeThemePreview {
        Box(Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
        ) {
            AccessibilityPage()
        }
    }
}
