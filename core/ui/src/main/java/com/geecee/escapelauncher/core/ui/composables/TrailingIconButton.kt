package com.geecee.escapelauncher.core.ui.composables

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private val GroupEdgeCornerRadius = 24.dp
private val DefaultCornerRadius = 8.dp

/**
 * Square trailing icon action button designed to sit beside a grouped settings row such as
 * [com.geecee.escapelauncher.core.ui.composables.settings.SettingsButton].
 */
@Composable
fun TrailingIconButton(
    icon: ImageVector,
    contentDescription: String,
    roundTopEnd: Boolean,
    roundBottomEnd: Boolean,
    modifier: Modifier = Modifier
) {
    val topEndRadius by animateDpAsState(
        targetValue = if (roundTopEnd) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "topEndRadius"
    )
    val bottomEndRadius by animateDpAsState(
        targetValue = if (roundBottomEnd) GroupEdgeCornerRadius else DefaultCornerRadius,
        animationSpec = tween(200),
        label = "bottomEndRadius"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.width(2.dp))

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .padding(vertical = 1.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = DefaultCornerRadius,
                        topEnd = topEndRadius,
                        bottomStart = DefaultCornerRadius,
                        bottomEnd = bottomEndRadius
                    )
                )
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .then(modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
