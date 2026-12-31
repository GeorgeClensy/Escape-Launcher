package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily

/**
 * Switch for setting with a label on the left
 *
 * @param label The text for the label
 * @param subtitle Optional secondary text shown below the label
 * @param checked Whether the switch is on or not
 * @param onCheckedChange Function with Boolean passed that's executed when the switch is pressed
 * @param isTopOfGroup Whether this item is the first in a group of settings
 * @param isBottomOfGroup Whether this item is the last in a group of settings
 * @param enabled Whether the switch is interactive
 * @param fontFamily Font family for the label
 * @param trailingContent Optional composable content displayed beside the switch
 * @param alwaysHardEndSide Whether to keep the end corners unrounded (e.g. when trailing content is visible)
 */
@Composable
fun SettingsSwitch(
    modifier: Modifier = Modifier,
    label: String,
    subtitle: String = "",
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    enabled: Boolean = true,
    fontFamily: FontFamily? = MaterialTheme.typography.bodyMedium.fontFamily,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    alwaysHardEndSide: Boolean = trailingContent != null
) {
    SettingsItem(
        modifier = modifier,
        label = label,
        subtitle = subtitle,
        onClick = { onCheckedChange(!checked) },
        isTopOfGroup = isTopOfGroup,
        isBottomOfGroup = isBottomOfGroup,
        enabled = enabled,
        fontFamily = fontFamily,
        trailingContent = trailingContent,
        alwaysHardEndSide = alwaysHardEndSide
    ) {
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            thumbContent = {
                Icon(
                    imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            })
    }
}
