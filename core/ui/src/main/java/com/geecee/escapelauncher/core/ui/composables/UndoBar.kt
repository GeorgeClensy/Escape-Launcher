package com.geecee.escapelauncher.core.ui.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R

@Composable
fun UndoBar(
    modifier: Modifier = Modifier,
    text: String = "",
    visible: Boolean = true,
    onUndo: () -> Unit,
    innerBottomPadding: Dp
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier.padding(
                start = 16.dp, end = 16.dp, top = 12.dp, bottom = innerBottomPadding
            ),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 3.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(if(text == "") 0.dp else 8.dp)
            ) {
                if(text != "") {
                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 0.dp
                ) {
                    TextButton(
                        onClick = onUndo
                    ) {
                        Text(
                            text = stringResource(R.string.undo),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PrevUndoBar() {
    EscapeThemePreview {
        UndoBar(
            innerBottomPadding = 16.dp, onUndo = {

            })
    }
}

@Preview
@Composable
fun PrevUndoBarText() {
    EscapeThemePreview {
        UndoBar(
            innerBottomPadding = 16.dp,
            text = "Widget Removed",
            onUndo = {

            })
    }
}