package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A setting item with a label on the left, a Slider in the middle, and a reset Icon on the right.
 *
 * @param label The text for the label displayed to the left of the slider.
 * @param subtitle Optional secondary text shown below the label.
 * @param value The current value of the slider.
 * @param onValueChange Callback that is invoked when the slider's value changes.
 * @param valueRange The range of values that the slider can take.
 * @param steps The number of discrete steps the slider can snap to between the min and max values.
 * @param onReset Callback that is invoked when the reset icon is clicked.
 * @param modifier Optional [Modifier] for this composable.
 * @param isTopOfGroup Whether this item is the first in a group of settings, for corner rounding.
 * @param isBottomOfGroup Whether this item is the last in a group of settings, for corner rounding.
 * @param resetButtonContentDescription Content description for the reset button.
 * @param enabled Whether the slider and reset button are interactive.
 * @param trailingContent Optional composable content displayed beside the item.
 * @param alwaysHardEndSide Whether to keep the end corners unrounded (e.g. when trailing content is visible).
 */
@Composable
fun SettingsSlider(
    modifier: Modifier = Modifier,
    label: String,
    subtitle: String = "",
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onReset: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    resetButtonContentDescription: String,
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
        labelStyle = MaterialTheme.typography.bodyLarge,
        trailingContent = trailingContent,
        alwaysHardEndSide = alwaysHardEndSide
    ) {
        Slider(
            state = rememberSliderState(
                value = value,
                steps = steps,
                trackRange = valueRange
            ),
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1.5f)
                .padding(start = 8.dp, end = 16.dp),
            enabled = enabled
        )

        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = resetButtonContentDescription,
            modifier = Modifier
                .size(40.dp)
                .padding(start = 8.dp)
                .clickable(enabled = enabled, onClick = onReset),
            tint = LocalContentColor.current
        )
    }
}
