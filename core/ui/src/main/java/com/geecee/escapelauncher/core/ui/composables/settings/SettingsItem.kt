package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geecee.escapelauncher.core.ui.composables.AutoResizingText

private val GroupEdgeCornerRadius = 24.dp
private val DefaultCornerRadius = 8.dp

/**
 * Shared animated corner shape for grouped settings items
 */
@Composable
internal fun rememberSettingsItemShape(
    isTopOfGroup: Boolean,
    isBottomOfGroup: Boolean,
    hardEndSide: Boolean
): RoundedCornerShape {
    val topStart by animateDpAsState(
        targetValue = if (isTopOfGroup) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "topStartRadius"
    )
    val topEnd by animateDpAsState(
        targetValue = if (isTopOfGroup && !hardEndSide) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "topEndRadius"
    )
    val bottomStart by animateDpAsState(
        targetValue = if (isBottomOfGroup) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "bottomStartRadius"
    )
    val bottomEnd by animateDpAsState(
        targetValue = if (isBottomOfGroup && !hardEndSide) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "bottomEndRadius"
    )

    return RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart
    )
}

/**
 * Shared settings item container with label, optional subtitle, inner content and optional
 * trailing content shown beside the card (such as a [com.geecee.escapelauncher.core.ui.composables.TrailingIconButton]).
 *
 * @param label The main text shown on the item
 * @param subtitle Optional secondary text shown below the label
 * @param onClick Called when the item is clicked. If null, the card itself is not clickable
 * @param isTopOfGroup Whether this item is at the top of a group of items, for corner rounding
 * @param isBottomOfGroup Whether this item is at the bottom of a group of items, for corner rounding
 * @param enabled Whether the item is interactive
 * @param isSelected Whether the item is selected, changing its container colour
 * @param fontFamily Font family for the label
 * @param labelStyle Text style for the label
 * @param useAutoResize Whether to use AutoResizingText or standard ellipsised text for the label
 * @param trailingContent Optional composable displayed beside the card
 * @param alwaysHardEndSide Whether to keep the end corners unrounded when trailing content is present
 * @param content Optional content displayed inside the card to the right of the label
 */
@Composable
fun SettingsItem(
    modifier: Modifier = Modifier,
    label: String,
    subtitle: String = "",
    onClick: (() -> Unit)? = null,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    enabled: Boolean = true,
    isSelected: Boolean = false,
    fontFamily: FontFamily? = MaterialTheme.typography.bodyMedium.fontFamily,
    labelStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    useAutoResize: Boolean = true,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    alwaysHardEndSide: Boolean = trailingContent != null,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    val shape = rememberSettingsItemShape(
        isTopOfGroup = isTopOfGroup,
        isBottomOfGroup = isBottomOfGroup,
        hardEndSide = alwaysHardEndSide
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
            isSelected -> MaterialTheme.colorScheme.surfaceContainerLow
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(durationMillis = 300),
        label = "containerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = if (enabled) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        },
        animationSpec = tween(durationMillis = 300),
        label = "contentColor"
    )

    val hasLabel = label.isNotEmpty() || subtitle.isNotEmpty()

    val card: @Composable (Modifier) -> Unit = { cardModifier ->
        SettingsItemCard(
            modifier = cardModifier.padding(vertical = 1.dp),
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            enabled = enabled,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasLabel) {
                    SettingsItemLabel(
                        label = label,
                        subtitle = subtitle,
                        fontFamily = fontFamily,
                        labelStyle = labelStyle,
                        useAutoResize = useAutoResize,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                }
                content?.invoke(this)
            }
        }
    }

    if (trailingContent != null) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            card(Modifier.weight(1f))
            trailingContent()
        }
    } else {
        card(modifier)
    }
}

@Composable
private fun SettingsItemCard(
    modifier: Modifier,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit
) {
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = contentColor,
        disabledContainerColor = containerColor,
        disabledContentColor = contentColor
    )

    if (onClick != null) {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            onClick = onClick,
            enabled = enabled
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors
        ) {
            content()
        }
    }
}

@Composable
internal fun SettingsItemLabel(
    label: String,
    subtitle: String,
    fontFamily: FontFamily?,
    labelStyle: TextStyle,
    useAutoResize: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (label.isNotEmpty()) {
            if (useAutoResize) {
                AutoResizingText(
                    text = label,
                    style = labelStyle,
                    fontFamily = fontFamily,
                    color = LocalContentColor.current
                )
            } else {
                Text(
                    text = label,
                    style = labelStyle,
                    fontFamily = fontFamily,
                    color = LocalContentColor.current,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp)
            )
        }
    }
}
