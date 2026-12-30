package com.geecee.escapelauncher.core.ui.composables.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.ui.composables.AutoResizingText

/**
 * Settings navigation item with label and optional trailing content
 *
 * @param label The text to be shown
 * @param onClick When composable is clicked
 * @param isTopOfGroup Whether this item is at the top of a group of items, for corner rounding
 * @param isBottomOfGroup Whether this item is at the bottom of a group of items, for corner rounding
 * @param useAutoResize Whether to use the expensive AutoResizingText or a standard Text with ellipsis
 * @param alwaysHardEndSide Whether to keep the end corners unrounded (e.g. when trailing content is visible)
 * @param trailingContent Optional composable content displayed beside the button (such as a [com.geecee.escapelauncher.core.ui.composables.TrailingIconButton])
 */
@Composable
fun SettingsButton(
    modifier: Modifier = Modifier,
    label: String,
    onClick: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    fontFamily: FontFamily? = MaterialTheme.typography.bodyMedium.fontFamily,
    isDisabled: Boolean = false,
    useAutoResize: Boolean = true,
    isSelected: Boolean = false,
    alwaysHardEndSide: Boolean = false,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    // Define the base corner size
    val groupEdgeCornerRadius = 24.dp
    val defaultCornerRadius = 8.dp

    val topStartRadius by animateDpAsState(
        targetValue = if (isTopOfGroup) groupEdgeCornerRadius else defaultCornerRadius,
        label = "topStartRadius",
        animationSpec = tween(200)
    )
    val topEndRadius by animateDpAsState(
        targetValue = if (isTopOfGroup && !alwaysHardEndSide) groupEdgeCornerRadius else defaultCornerRadius,
        label = "topEndRadius",
        animationSpec = tween(200)
    )
    val bottomStartRadius by animateDpAsState(
        targetValue = if (isBottomOfGroup) groupEdgeCornerRadius else defaultCornerRadius,
        label = "bottomStartRadius",
        animationSpec = tween(200)
    )
    val bottomEndRadius by animateDpAsState(
        targetValue = if (isBottomOfGroup && !alwaysHardEndSide) groupEdgeCornerRadius else defaultCornerRadius,
        label = "bottomEndRadius",
        animationSpec = tween(200)
    )

    val animatedContainerColor by animateColorAsState(
        targetValue = if (isDisabled) MaterialTheme.colorScheme.surfaceContainerLow else if (isSelected) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = tween(durationMillis = 300),
        label = "containerColor"
    )

    val animatedContentColor by animateColorAsState(
        targetValue = if (!isDisabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 300),
        label = "contentColor"
    )

    val buttonCard: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            modifier = cardModifier.padding(vertical = 1.dp),
            shape = RoundedCornerShape(
                topStart = topStartRadius,
                topEnd = topEndRadius,
                bottomEnd = bottomEndRadius,
                bottomStart = bottomStartRadius
            ),
            colors = CardDefaults.cardColors(
                containerColor = animatedContainerColor,
                contentColor = animatedContentColor
            ),
            onClick = onClick,
            enabled = !isDisabled
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (useAutoResize) {
                    AutoResizingText(
                        text = label,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily
                    )
                } else {
                    Text(
                        text = label,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
            buttonCard(Modifier.weight(1f))
            trailingContent()
        }
    } else {
        buttonCard(modifier)
    }
}
