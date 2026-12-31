package com.geecee.escapelauncher.feature.onboarding.permissions

import android.os.Build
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsNavigationItem
import com.geecee.escapelauncher.core.ui.utils.rememberLocationPermissionController
import com.geecee.escapelauncher.core.ui.utils.rememberNotificationPermissionController

@Composable
fun PermissionsPage(
    modifier: Modifier = Modifier
) {
    val locationPermissionController = rememberLocationPermissionController()
    val isLocationGranted = locationPermissionController.isGranted
    val notificationPermissionController = rememberNotificationPermissionController()
    val isNotificationGranted = notificationPermissionController.isGranted
    val showNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    Box(
        modifier
            .fillMaxSize()
            .padding(start = 30.dp, end = 30.dp)
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState())
        ) {
            PermissionSection(
                title = stringResource(R.string.location_permission),
                description = stringResource(R.string.weather_requires_location),
                isGranted = isLocationGranted,
                onRequest = {
                    if (!isLocationGranted) {
                        locationPermissionController.requestOrOpenSettings()
                    }
                }
            )

            if (showNotificationPermission) {
                Spacer(Modifier.height(30.dp))

                PermissionSection(
                    title = stringResource(R.string.notification_permission),
                    description = stringResource(R.string.notifications_description),
                    isGranted = isNotificationGranted,
                    onRequest = {
                        if (!isNotificationGranted) {
                            notificationPermissionController.requestOrOpenSettings()
                        }
                    }
                )
            }

            Spacer(Modifier.height(50.dp))
        }
    }
}

@Composable
private fun PermissionSection(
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
        label = if (isGranted) stringResource(R.string.done) else stringResource(R.string.grant_accessibility),
        onClick = onRequest,
        diagonalArrow = !isGranted,
        isTopOfGroup = true,
        isBottomOfGroup = true,
        replaceIconWhichCheck = isGranted
    )
}

@Preview
@Composable
fun PrevPermissionsPage() {
    EscapeThemePreview {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            PermissionsPage()
        }
    }
}
