package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp

/**
 * Settings navigation item with label and arrow
 *
 * @param label The text to be shown
 * @param subtitle Optional secondary text shown below the label
 * @param diagonalArrow Whether the arrow should be pointed upwards to signal that pressing this will take you out of Escape Launcher
 * @param replaceIconWhichCheck Will replace the icon with a tick
 * @param onClick When composable is clicked
 * @param isTopOfGroup Whether this item is at the top of a group of items, for corner rounding
 * @param isBottomOfGroup Whether this item is at the bottom of a group of items, for corner rounding
 * @param enabled Whether the item is interactive
 * @param trailingContent Optional composable content displayed beside the item
 * @param alwaysHardEndSide Whether to keep the end corners unrounded (e.g. when trailing content is visible)
 */
@Composable
fun SettingsNavigationItem(
    modifier: Modifier = Modifier,
    label: String,
    subtitle: String = "",
    diagonalArrow: Boolean?,
    replaceIconWhichCheck: Boolean = false,
    onClick: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    enabled: Boolean = true,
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
        trailingContent = trailingContent,
        alwaysHardEndSide = alwaysHardEndSide
    ) {
        val iconModifier = Modifier.size(24.dp)
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(40.dp),
            shadowElevation = 0.dp
        ) {
            if (replaceIconWhichCheck) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = iconModifier
                        .padding(8.dp)
                        .align(Alignment.CenterVertically),
                    tint = LocalContentColor.current
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = if (diagonalArrow == true) iconModifier.rotate(-45f)
                        .padding(8.dp)
                        .align(Alignment.CenterVertically) else iconModifier
                        .padding(8.dp)
                        .align(Alignment.CenterVertically),
                    tint = LocalContentColor.current
                )
            }
        }
    }
}
