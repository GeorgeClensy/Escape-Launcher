package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A setting item with a label on the left and a SingleChoiceSegmentedButtonRow on the right.
 *
 * @param label The text for the label.
 * @param subtitle Optional secondary text shown below the label.
 * @param options A list of strings representing the choices for the segmented buttons.
 * @param selectedIndex The currently selected index in the options list.
 * @param onSelectedIndexChange Callback that is invoked when the selection changes.
 * @param isTopOfGroup Whether this item is the first in a group of settings.
 * @param isBottomOfGroup Whether this item is the last in a group of settings.
 * @param enabled Whether the segmented buttons are interactive.
 * @param trailingContent Optional composable content displayed beside the item.
 * @param alwaysHardEndSide Whether to keep the end corners unrounded (e.g. when trailing content is visible).
 */
@Composable
fun SettingsSingleChoiceSegmentedButtons(
    modifier: Modifier = Modifier,
    label: String,
    subtitle: String = "",
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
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
        isTopOfGroup = isTopOfGroup,
        isBottomOfGroup = isBottomOfGroup,
        enabled = enabled,
        trailingContent = trailingContent,
        alwaysHardEndSide = alwaysHardEndSide
    ) {
        val hasLabel = label.isNotEmpty() || subtitle.isNotEmpty()
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .padding(start = if (hasLabel) 8.dp else 0.dp)
                .weight(4f)
        ) {
            options.forEachIndexed { index, optionLabel ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    onClick = { onSelectedIndexChange(index) },
                    selected = index == selectedIndex,
                    enabled = enabled
                ) {
                    Text(text = optionLabel, overflow = TextOverflow.Ellipsis, maxLines = 1)
                }
            }
        }
    }
}
