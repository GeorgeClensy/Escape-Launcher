package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SettingsSpacer(
    modifier: Modifier = Modifier, height: Dp = 30.dp
) {
    Spacer(modifier = modifier.height(height))
}
