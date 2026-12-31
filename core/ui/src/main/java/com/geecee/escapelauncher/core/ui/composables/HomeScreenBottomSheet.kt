package com.geecee.escapelauncher.core.ui.composables

import android.content.ComponentName
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.common.stripDanglingMarks
import com.geecee.escapelauncher.core.model.AppAction
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.theme.EscapeThemePreview
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.utils.bouncyPress
import com.geecee.escapelauncher.core.ui.utils.rememberAnimatedCornerShape

/**
 * Bottom Sheet home screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState? = null,
    app: InstalledApp,
    actions: List<AppAction>,
    shortcutActions: List<AppAction> = listOf(),
    useDarkStatusBarIcons: Boolean? = null,
    onAppOpen: () -> Unit = {},
    onDismissRequest: () -> Unit
) {
    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState ?: rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        properties = ModalBottomSheetProperties(
            isAppearanceLightStatusBars = useDarkStatusBarIcons ?: isLightSurface,
            isAppearanceLightNavigationBars = isLightSurface
        )
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            val headerCardInteractionSource = remember { MutableInteractionSource() }
            val headerCardShape =
                rememberAnimatedCornerShape(interactionSource = headerCardInteractionSource)
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .bouncyPress(
                        interactionSource = headerCardInteractionSource,
                        scaleDown = 0.96f,
                        animationSpec = tween(200)
                    ),
                shape = headerCardShape,
                colors = CardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurface
                ),
                onClick = {
                    onAppOpen()
                },
                interactionSource = headerCardInteractionSource,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    AppIcon(
                        app = app, modifier = Modifier.size(48.dp)
                    )
                    Text(
                        app.displayName,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(
                        Modifier.width(2.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // App Actions
            if (shortcutActions.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )

                    shortcutActions.filter { it.isVisible(app) }.forEach { action ->
                        AppShortcutItem(
                            action = action, app = app, modifier = Modifier.padding(end = 8.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }

            // Actions
            val visibleActions = remember(actions, app) {
                actions.filter { it.isVisible(app) }
            }

            val outerRadius = 24.dp
            val innerRadius = 8.dp

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                visibleActions.forEachIndexed { index, action ->
                    val isFirst = index == 0
                    val isLast = index == visibleActions.lastIndex

                    val shape = RoundedCornerShape(
                        topStart = if (isFirst) outerRadius else innerRadius,
                        topEnd = if (isFirst) outerRadius else innerRadius,
                        bottomStart = if (isLast) outerRadius else innerRadius,
                        bottomEnd = if (isLast) outerRadius else innerRadius
                    )

                    AppActionItem(
                        action = action, app = app, shape = shape
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}

@Composable
private fun AppActionItem(
    modifier: Modifier = Modifier,
    action: AppAction,
    app: InstalledApp,
    shape: CornerBasedShape = MaterialTheme.shapes.large
) {
    val label = action.label ?: action.labelRes?.let { stringResource(it) } ?: ""
    Card(
        shape = shape, colors = CardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        ), modifier = modifier.fillMaxWidth(), onClick = {
            action.onClick(app)
        }) {
        Text(
            text = label,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 24.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
@Preview
private fun PreviewAppActionItem() {
    EscapeThemePreview {
        AppActionItem(
            action = AppAction(
                labelRes = R.string.uninstall,
            ) {}, app = InstalledApp(
                displayName = "Your App",
                packageName = "com.test.app",
                componentName = ComponentName("com.test.app", "com.test.app")
            )
        )
    }
}

@Composable
private fun AppShortcutItem(
    modifier: Modifier = Modifier, action: AppAction, app: InstalledApp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberAnimatedCornerShape(
        interactionSource = interactionSource,
        defaultRadius = 32.dp,
        pressedRadius = 16.dp
    )

    val label = action.label ?: action.labelRes?.let { stringResource(it) } ?: ""
    Card(
        shape = shape,
        colors = CardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        onClick = { action.onClick(app) },
        interactionSource = interactionSource,
        modifier = modifier
    ) {
        Text(
            text = label.stripDanglingMarks(),
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 24.dp),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun PrevAppShortcutItem() {
    EscapeThemePreview {
        AppShortcutItem(
            action = AppAction(labelRes = R.string.pink, onClick = {}), app = InstalledApp(
                displayName = "Your App",
                packageName = "com.test.app",
                componentName = ComponentName("com.test.app", "com.test.app")
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(device = "id:pixel_9a")
@Composable
fun PrevHomeScreenBottomSheet() {
    EscapeThemePreview {
        Box(Modifier.fillMaxSize()) {
            HomeScreenBottomSheet(
                sheetState = rememberBottomSheetState(initialValue = SheetValue.Expanded),
                app = InstalledApp(
                    displayName = "Your App",
                    packageName = "com.test.app",
                    componentName = ComponentName("com.test.app", "com.test.app")
                ),
                actions = listOf(
                    AppAction(labelRes = R.string.uninstall, onClick = {}),
                    AppAction(labelRes = R.string.add_to_fav, onClick = {}),
                    AppAction(labelRes = R.string.hide, onClick = {}),
                    AppAction(labelRes = R.string.app_info, onClick = {}),
                    AppAction(labelRes = R.string.add_open_challenge, onClick = {})
                ),
                shortcutActions = listOf(
                    AppAction(labelRes = R.string.pink, onClick = {}),
                    AppAction(labelRes = R.string.purple, onClick = {}),
                    AppAction(labelRes = R.string.blue, onClick = {})
                ),
                onDismissRequest = {})
        }
    }
}