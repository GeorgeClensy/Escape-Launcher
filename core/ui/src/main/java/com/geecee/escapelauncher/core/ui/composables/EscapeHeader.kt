package com.geecee.escapelauncher.core.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.utils.bouncyClickable

/**
 * Title header with back button
 *
 * @param title The text shown on the header
 */
@Composable
fun EscapeHeader(
    modifier: Modifier = Modifier,
    goBack: () -> Unit,
    title: String,
    hideBack: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
    padding: Boolean = true
) {
    Row(
        modifier = modifier
            .clickable(
                onClick = { goBack() }
            )
            .padding(
                0.dp, if (padding) {
                    128.dp
                } else {
                    0.dp
                }, 0.dp, 16.dp
            )
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!hideBack) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(40.dp),
                shadowElevation = 0.dp
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Go Back",
                    tint = color,
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.CenterVertically)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        AutoResizingText(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
    }
}


/**
 * @param title The text shown on the subhead
 */
@Composable
fun EscapeSubhead(
    modifier: Modifier = Modifier,
    topPadding: Dp = 24.dp,
    alignment: Arrangement.Horizontal = Arrangement.Start,
    title: String
) {
    Row(
        modifier = modifier
            .padding(0.dp, topPadding, 0.dp, 2.dp)
            .fillMaxWidth(),
        horizontalArrangement = alignment
    ) {
        Card(
            shape = CircleShape, colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ), modifier = Modifier.bouncyClickable {}) {
            Box(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Preview
@Composable
private fun EscapeHeaderPreview() {
    EscapeThemePreview {
        EscapeHeader(
            goBack = {}, title = "Title"
        )
    }
}


@Preview
@Composable
private fun EscapeSubheadPreview() {
    EscapeThemePreview {
        EscapeSubhead(
            title = "Subhead Title"
        )
    }
}
