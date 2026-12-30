package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily

/**
 * Settings button with label, optional subtitle and optional trailing content
 *
 * @param label The text to be shown
 * @param subtitle Optional secondary text shown below the label
 * @param onClick When composable is clicked
 * @param isTopOfGroup Whether this item is at the top of a group of items, for corner rounding
 * @param isBottomOfGroup Whether this item is at the bottom of a group of items, for corner rounding
 * @param fontFamily Font family for the label
 * @param enabled Whether the button is interactive
 * @param useAutoResize Whether to use the expensive AutoResizingText or a standard Text with ellipsis
 * @param isSelected Whether the item is selected
 * @param trailingContent Optional composable content displayed beside the button (such as a [com.geecee.escapelauncher.core.ui.composables.TrailingIconButton])
 * @param alwaysHardEndSide Whether to keep the end corners unrounded (e.g. when trailing content is visible)
 */
@Composable
fun SettingsButton(
    modifier: Modifier = Modifier,
    label: String,
    subtitle: String = "",
    onClick: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    fontFamily: FontFamily? = MaterialTheme.typography.bodyMedium.fontFamily,
    enabled: Boolean = true,
    useAutoResize: Boolean = true,
    isSelected: Boolean = false,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    alwaysHardEndSide: Boolean = trailingContent != null
) {
    SettingsItem(
        modifier = modifier,
        label = label,
        subtitle = subtitle,
        onClick = onClick,
        isTopOfGroup = isTopOfGroup,
        isBottomOfGroup = isBottomOfGroup,
        enabled = enabled,
        isSelected = isSelected,
        fontFamily = fontFamily,
        useAutoResize = useAutoResize,
        trailingContent = trailingContent,
        alwaysHardEndSide = alwaysHardEndSide
    )
}
