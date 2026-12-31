package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R

@Composable
fun NotificationPermission(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SettingsMessage(
        modifier = modifier,
        onClick = onClick,
        title = stringResource(R.string.notification_permission),
        message = stringResource(R.string.notifications_description),
        icon = Icons.Rounded.Notifications,
        iconContentDescription = stringResource(R.string.notification_permission),
        buttonText = stringResource(R.string.click_to_allow)
    )
}

@Preview
@Composable
fun PrevNotificationPermission() {
    EscapeThemePreview {
        NotificationPermission (
            onClick = {}
        )
    }
}
