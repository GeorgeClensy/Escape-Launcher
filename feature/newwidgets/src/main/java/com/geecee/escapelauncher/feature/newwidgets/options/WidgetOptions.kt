package com.geecee.escapelauncher.feature.newwidgets.options

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.ui.DefaultSettingsUi
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.Clock
import com.geecee.escapelauncher.core.ui.composables.EscapeHeader
import com.geecee.escapelauncher.core.ui.composables.GlanceWidget
import com.geecee.escapelauncher.core.ui.composables.HomeScreenItem
import com.geecee.escapelauncher.core.ui.composables.TrailingIconButton
import com.geecee.escapelauncher.core.ui.composables.UndoBar
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsButton
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSlider
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSmallSpacer
import com.geecee.escapelauncher.feature.newwidgets.WidgetAddFlow
import com.geecee.escapelauncher.feature.newwidgets.WidgetRenderer
import com.geecee.escapelauncher.feature.newwidgets.picker.CustomWidgetPicker
import kotlin.math.roundToInt

/**
 * Widget Setup screen
 *
 * @param onBackClick When back button is pressed
 */
@Composable
fun WidgetOptions(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showWallpaperCutout: Boolean = true,
    backProgress: Float = 0f,
    viewModel: WidgetOptionsViewModel = hiltViewModel()
) {
    var showCustomPicker by remember { mutableStateOf(false) }
    var selectedProviderInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) } // This is the data for the widget, it tells the launcher which actual widget were working with

    val widgetOffset by viewModel.widgetOffset.collectAsState(initial = DefaultSettings.WIDGET_OFFSET)
    val homeAlignment by viewModel.homeAlignment.collectAsState(initial = DefaultSettingsUi.HOME_ALIGNMENT)
    val widgetHeight by viewModel.widgetHeight.collectAsState(initial = DefaultSettings.WIDGET_HEIGHT)
    val widgetWidth by viewModel.widgetWidth.collectAsState(initial = DefaultSettings.WIDGET_WIDTH)
    val widgetId by viewModel.widgetId.collectAsState(initial = DefaultSettings.WIDGET_ID)
    val hasWidget = widgetId != AppWidgetManager.INVALID_APPWIDGET_ID

    // Holds the removed widget's ID until permanently deleted or undone
    val pendingDeletedWidgetId by viewModel.pendingDeletedWidgetId.collectAsState(
        initial = AppWidgetManager.INVALID_APPWIDGET_ID
    )
    val undoVisible = pendingDeletedWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID

    // Modular Widget Addition Flow
    selectedProviderInfo?.let { info ->
        WidgetAddFlow(providerInfo = info, onWidgetConfigured = { newId ->
            viewModel.onWidgetConfigured(widgetId, newId)
            selectedProviderInfo = null
        }, onCancel = {
            selectedProviderInfo = null
        })
    }

    if (showCustomPicker) {
        CustomWidgetPicker(onWidgetSelected = { info ->
            selectedProviderInfo = info
            showCustomPicker = false
        }, onDismiss = { showCustomPicker = false })
    }

    val showWallpaper by viewModel.showWallpaper.collectAsState(initial = DefaultSettings.SHOW_WALLPAPER)

    val listState = rememberLazyListState()
    val previewCornerRadius = 24.dp
    val previewShape = RoundedCornerShape(previewCornerRadius)

    val guideColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val density = LocalDensity.current
    val dashEffect = remember(density) {
        with(density) {
            PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), 0f)
        }
    }

    val showClock by viewModel.showClock.collectAsState(initial = DefaultSettings.SHOW_CLOCK)
    val bigClock by viewModel.bigClock.collectAsState(initial = DefaultSettings.BIG_CLOCK)
    val showDate by viewModel.showDate.collectAsState(initial = DefaultSettings.SHOW_DATE)
    val showScreenTimeHome by viewModel.showScreenTimeHome.collectAsState(initial = DefaultSettings.SHOW_SCREEN_TIME_HOME)
    val showScreenTimeApp by viewModel.showScreenTimeApp.collectAsState(initial = DefaultSettings.SHOW_SCREEN_TIME_APP)

    // Matches Home.kt's exact colours and shadows
    val homeItemColor =
        if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary
    val homeScreenTimeColor =
        if (showWallpaper) MaterialTheme.colorScheme.secondaryFixed else MaterialTheme.colorScheme.primary
    val homeScreenTimeAlpha = if (showWallpaper) 1f else 0.5f

    Box(modifier.fillMaxSize()) {
        WallpaperCutoutBackground(
            listState = listState,
            showWallpaper = showWallpaper,
            showWallpaperCutout = showWallpaperCutout,
            backProgress = backProgress,
            previewCornerRadius = previewCornerRadius
        )

        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 20.dp)
        ) {
            item(key = "header") {
                EscapeHeader(
                    goBack = onBackClick, title = stringResource(R.string.widget)
                )
            }

            item(key = "select_widget") {
                SettingsButton(
                    label = stringResource(R.string.select_widget),
                    isTopOfGroup = true,
                    isBottomOfGroup = true,
                    alwaysHardEndSide = hasWidget,
                    onClick = { showCustomPicker = true },
                    trailingContent = {
                        AnimatedVisibility(
                            visible = hasWidget,
                            enter = expandHorizontally(
                                animationSpec = tween(200), expandFrom = Alignment.End
                            ) + fadeIn(animationSpec = tween(200)),
                            exit = shrinkHorizontally(
                                animationSpec = tween(200), shrinkTowards = Alignment.End
                            ) + fadeOut(animationSpec = tween(200)),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            TrailingIconButton(
                                icon = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.remove_widget),
                                roundTopEnd = true,
                                roundBottomEnd = true,
                                modifier = Modifier.clickable {
                                    viewModel.removeWidget(widgetId)
                                })
                        }
                    })
            }

            item(key = "spacer1") { SettingsSmallSpacer() }

            // Offset slider (continuous, no discrete snapping)
            item(key = "offset_slider") {
                SettingsSlider(
                    label = stringResource(R.string.offset),
                    value = widgetOffset,
                    onValueChange = {
                        viewModel.setWidgetOffset(it)
                    },
                    valueRange = -20f..20f,
                    steps = 0,
                    resetButtonContentDescription = stringResource(R.string.reset_to_default),
                    onReset = {
                        viewModel.setWidgetOffset(0f)
                    },
                    isTopOfGroup = true,
                    isBottomOfGroup = true
                )
            }

            item(key = "spacer2") { SettingsSmallSpacer() }

            if (hasWidget) {
                item(key = "widget_renderer") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(previewShape)
                            .then(
                                if (!showWallpaper) {
                                    Modifier
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            shape = previewShape
                                        )
                                } else {
                                    Modifier
                                }
                            )
                            .drawWithContent {
                                drawContent()

                                val lineX = when (homeAlignment) {
                                    Alignment.Start -> 10.dp.toPx()
                                    Alignment.End -> size.width - 10.dp.toPx()
                                    else -> size.width / 2f
                                }

                                drawLine(
                                    color = guideColor,
                                    start = Offset(x = lineX, y = 0f),
                                    end = Offset(x = lineX, y = size.height),
                                    strokeWidth = 1.5.dp.toPx(),
                                    pathEffect = dashEffect
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 24.dp),
                        contentAlignment = when (homeAlignment) {
                            Alignment.Start -> Alignment.CenterStart
                            Alignment.End -> Alignment.CenterEnd
                            else -> Alignment.Center
                        }
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val maxWidgetWidth = maxWidth.value.coerceIn(100f, 400f)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = homeAlignment
                            ) {
                                if (showClock) {
                                    Spacer(Modifier.height(8.dp))

                                    Clock(
                                        hour = 12,
                                        minute = 30,
                                        bigClock = bigClock,
                                        homeAlignment = homeAlignment,
                                        onClockClick = {},
                                        color = homeItemColor,
                                        shadow = showWallpaper,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                }

                                if (showDate || showScreenTimeHome) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.clearAndSetSemantics {}
                                    ) {
                                        if (showDate) {
                                            GlanceWidget(
                                                text = "Wed 30 Dec",
                                                icon = null,
                                                iconContentDescription = "",
                                                homeAlignment = homeAlignment,
                                                small = true,
                                                onClick = {},
                                                shadow = showWallpaper,
                                                color = homeItemColor
                                            )
                                        }

                                        if (showScreenTimeHome) {
                                            GlanceWidget(
                                                text = "1h 24m",
                                                icon = Icons.Rounded.Timer,
                                                iconContentDescription = "",
                                                homeAlignment = homeAlignment,
                                                small = true,
                                                onClick = {},
                                                shadow = showWallpaper,
                                                color = homeItemColor
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                ResizableWidgetBox(
                                    width = widgetWidth,
                                    height = widgetHeight,
                                    minWidth = 100f,
                                    maxWidth = maxWidgetWidth,
                                    minHeight = 100f,
                                    maxHeight = 400f,
                                    homeAlignment = homeAlignment,
                                    borderColor = homeItemColor,
                                    onWidthCommit = { viewModel.setWidgetWidth(it) },
                                    onHeightCommit = { viewModel.setWidgetHeight(it) },
                                    modifier = Modifier.offset {
                                        IntOffset(widgetOffset.dp.toPx().roundToInt(), 0)
                                    }
                                ) {
                                    WidgetRenderer(
                                        appWidgetId = widgetId,
                                        widgetHostManager = viewModel.widgetHostManager,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                HomeScreenItem(
                                    appName = "App One",
                                    screenTime = "42m",
                                    onAppClick = {},
                                    onAppLongClick = {},
                                    showScreenTime = showScreenTimeApp,
                                    alignment = homeAlignment,
                                    shadow = showWallpaper,
                                    color = homeItemColor,
                                    screenTimeColor = homeScreenTimeColor,
                                    screenTimeAlpha = homeScreenTimeAlpha,
                                    modifier = Modifier.clearAndSetSemantics {}
                                )

                                HomeScreenItem(
                                    appName = "App Two",
                                    screenTime = "18m",
                                    onAppClick = {},
                                    onAppLongClick = {},
                                    showScreenTime = showScreenTimeApp,
                                    alignment = homeAlignment,
                                    shadow = showWallpaper,
                                    color = homeItemColor,
                                    screenTimeColor = homeScreenTimeColor,
                                    screenTimeAlpha = homeScreenTimeAlpha,
                                    modifier = Modifier.clearAndSetSemantics {}
                                )
                            }
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(16.dp)
                )
            }
        }

        UndoBar(
            visible = undoVisible,
            text = stringResource(R.string.widget_removed),
            onUndo = {
                viewModel.undoRemoveWidget()
            },
            innerBottomPadding = 16.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}
