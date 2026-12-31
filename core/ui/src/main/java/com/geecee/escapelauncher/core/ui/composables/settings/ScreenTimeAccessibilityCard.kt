package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R

@Composable
fun ScreenTimeAccessibilityCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SettingsMessage(
        modifier = modifier,
        onClick = onClick,
        title = stringResource(R.string.enhance_screen_time),
        message = stringResource(R.string.enhanced_screen_time_description),
        icon = Icons.Rounded.HourglassEmpty,
        iconContentDescription = stringResource(R.string.enhanced_screen_time),
        buttonText = stringResource(R.string.click_to_allow)
    )
}

@Preview
@Composable
fun PrevScreenTimeAccessibilityCard() {
    EscapeThemePreview {
        ScreenTimeAccessibilityCard(
            onClick = {}
        )
    }
}