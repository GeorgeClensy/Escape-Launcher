package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R

@Composable
fun NotDefaultLauncher(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    SettingsMessage(
        modifier = modifier,
        onClick = onClick,
        title = stringResource(R.string.escape_not_default),
        message = stringResource(R.string.exiting_apps_will_take_you_home),
        icon = Icons.Rounded.Home,
        iconContentDescription = "Home",
        buttonText = stringResource(R.string.make_default_launcher)
    )
}

@Preview
@Composable
fun PrevNotDefaultLauncher() {
    EscapeThemePreview {
        NotDefaultLauncher(
            onClick = {}
        )
    }
}
