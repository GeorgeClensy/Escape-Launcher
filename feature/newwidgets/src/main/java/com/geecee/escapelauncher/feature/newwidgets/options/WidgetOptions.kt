package com.geecee.escapelauncher.feature.newwidgets.options

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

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
    var pendingDeletedWidgetId by rememberSaveable {
        mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID)
    }
    val undoVisible = pendingDeletedWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID

    // Permanently delete after 4 seconds if not undone
    LaunchedEffect(pendingDeletedWidgetId) {
        val idToDelete = pendingDeletedWidgetId
        if (idToDelete != AppWidgetManager.INVALID_APPWIDGET_ID) {
            delay(4.seconds)
            viewModel.widgetHostManager.deleteWidgetId(idToDelete)
            pendingDeletedWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        }
    }

    // Permanently delete when leaving this screen (ignoring screen rotation)
    val context = LocalContext.current
    val currentPendingId by rememberUpdatedState(pendingDeletedWidgetId)
    DisposableEffect(Unit) {
        onDispose {
            val isChangingConfig = context.findActivity()?.isChangingConfigurations == true
            if (!isChangingConfig && currentPendingId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                viewModel.widgetHostManager.deleteWidgetId(currentPendingId)
                pendingDeletedWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            }
        }
    }

    // Modular Widget Addition Flow
    selectedProviderInfo?.let { info ->
        WidgetAddFlow(providerInfo = info, onWidgetConfigured = { newId ->
            // Delete old active widget if it exists and is different
            if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && widgetId != newId) {
                viewModel.widgetHostManager.deleteWidgetId(widgetId)
            }
            // Delete pending-deleted widget if replaced during the undo window
            if (pendingDeletedWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && pendingDeletedWidgetId != newId) {
                viewModel.widgetHostManager.deleteWidgetId(pendingDeletedWidgetId)
            }
            pendingDeletedWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            viewModel.setWidgetId(newId)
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
    val useWallpaperCutout = showWallpaper && showWallpaperCutout

    val listState = rememberLazyListState()
    val backgroundColor = MaterialTheme.colorScheme.background
    val previewFallbackColor =
        MaterialTheme.colorScheme.surfaceContainerHigh // tweak this to whatever colour you want
    val previewCornerRadius = 24.dp
    val previewShape = RoundedCornerShape(previewCornerRadius)

    // Fades the fallback colour out to reveal the wallpaper when settled (only used when wallpaper mode is enabled)
    val fallbackAlpha = remember { Animatable(if (useWallpaperCutout) 0f else 1f) }
    LaunchedEffect(useWallpaperCutout) {
        if (useWallpaperCutout) {
            delay(150.milliseconds) // let cancelled predictive back finish settling
            fallbackAlpha.animateTo(0f, tween(200))
        } else {
            // Snap immediately so the wallpaper & previous screen never bleed through
            fallbackAlpha.snapTo(1f)
        }
    }

    // Tracks the gesture progress without snapping back to 0f on release when completing a swipe
    val latchedBackProgress = remember { Animatable(0f) }
    LaunchedEffect(useWallpaperCutout, backProgress) {
        if (useWallpaperCutout) {
            latchedBackProgress.animateTo(0f, tween(150))
        } else if (backProgress > 0f) {
            latchedBackProgress.snapTo(backProgress)
        }
    }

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
        if (showWallpaper) {
            // Makes the wallpaper cutout
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawBehind {
                        drawRect(color = backgroundColor)

                        val previewItem =
                            listState.layoutInfo.visibleItemsInfo.find { it.key == "widget_renderer" }

                        if (previewItem != null) {
                            val horizontalInset = 20.dp.toPx()
                            val rectTopLeft = Offset(
                                x = horizontalInset, y = previewItem.offset.toFloat()
                            )
                            val rectSize = Size(
                                width = (size.width - horizontalInset * 2).coerceAtLeast(0f),
                                height = previewItem.size.toFloat()
                            )
                            val radius = CornerRadius(previewCornerRadius.toPx())

                            if (useWallpaperCutout && fallbackAlpha.value < 1f) {
                                // Settled: show the real wallpaper
                                drawRoundRect(
                                    color = Color.Transparent,
                                    topLeft = rectTopLeft,
                                    size = rectSize,
                                    cornerRadius = radius,
                                    blendMode = BlendMode.Clear
                                )

                                // Fade fallback colour away to reveal the wallpaper
                                if (fallbackAlpha.value > 0f) {
                                    drawRoundRect(
                                        color = previewFallbackColor.copy(alpha = fallbackAlpha.value),
                                        topLeft = rectTopLeft,
                                        size = rectSize,
                                        cornerRadius = radius
                                    )
                                }
                            } else {
                                // Pulling back / transitioning: wallpaper is gone instantly,
                                // solid card colour blends into the screen background as you pull
                                drawRoundRect(
                                    color = lerp(
                                        previewFallbackColor, backgroundColor, latchedBackProgress.value
                                    ), topLeft = rectTopLeft, size = rectSize, cornerRadius = radius
                                )
                            }
                        }
                    }
            )
        } else {
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .background(backgroundColor)
            )
        }

        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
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
                                    if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                        if (pendingDeletedWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && pendingDeletedWidgetId != widgetId) {
                                            viewModel.widgetHostManager.deleteWidgetId(
                                                pendingDeletedWidgetId
                                            )
                                        }
                                        pendingDeletedWidgetId = widgetId
                                        // Remove immediately so it's gone from both preview and home screen
                                        viewModel.setWidgetId(AppWidgetManager.INVALID_APPWIDGET_ID)
                                    }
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
                val idToRestore = pendingDeletedWidgetId
                if (idToRestore != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    viewModel.setWidgetId(idToRestore)
                    pendingDeletedWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                }
            },
            innerBottomPadding = 16.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

private enum class ActiveResizeHandle { None, Left, Right, Bottom }

@Composable
private fun ResizableWidgetBox(
    width: Float,
    height: Float,
    minWidth: Float,
    maxWidth: Float,
    minHeight: Float,
    maxHeight: Float,
    homeAlignment: Alignment.Horizontal,
    borderColor: Color,
    onWidthCommit: (Float) -> Unit,
    onHeightCommit: (Float) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var activeHandle by remember { mutableStateOf(ActiveResizeHandle.None) }
    var localWidth by remember { mutableFloatStateOf(width) }
    var localHeight by remember { mutableFloatStateOf(height) }
    var dragStartWidth by remember { mutableFloatStateOf(width) }
    var dragStartHeight by remember { mutableFloatStateOf(height) }

    // Only sync when the upstream DataStore value actually changes while idle,
    // so releasing a drag never snaps back before the async write emits back.
    LaunchedEffect(width) {
        if (activeHandle == ActiveResizeHandle.None) {
            localWidth = width
        }
    }
    LaunchedEffect(height) {
        if (activeHandle == ActiveResizeHandle.None) {
            localHeight = height
        }
    }

    val displayWidth = localWidth.coerceIn(minWidth, maxWidth)
    val displayHeight = localHeight.coerceIn(minHeight, maxHeight)
    val isDragging = activeHandle != ActiveResizeHandle.None
    val showLeftHandle = homeAlignment == Alignment.End || homeAlignment == Alignment.CenterHorizontally
    val showRightHandle = homeAlignment == Alignment.Start || homeAlignment == Alignment.CenterHorizontally
    val widthMultiplier = if (homeAlignment == Alignment.CenterHorizontally) 2f else 1f
    val borderWidth by animateDpAsState(
        targetValue = if (isDragging) 4.dp else 3.dp,
        label = "widgetBorderWidth"
    )
    val borderShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier.size(displayWidth.dp, displayHeight.dp)
    ) {
        content()

        // Drawn over the widget so the solid outline stays crisp and full-thickness
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = borderShape
                )
        )

        if (showLeftHandle) {
            ResizeHandle(
                isDragging = activeHandle == ActiveResizeHandle.Left,
                color = borderColor,
                onDragStart = {
                    dragStartWidth = displayWidth
                    activeHandle = ActiveResizeHandle.Left
                },
                onDragDeltaWindow = { deltaPx ->
                    val deltaDp = deltaPx.x / density.density
                    localWidth = (dragStartWidth - deltaDp * widthMultiplier)
                        .coerceIn(minWidth, maxWidth)
                },
                onDragEnd = {
                    activeHandle = ActiveResizeHandle.None
                    onWidthCommit(localWidth.coerceIn(minWidth, maxWidth))
                },
                onDoubleTap = {
                    val resetWidth = DefaultSettings.WIDGET_WIDTH.coerceIn(minWidth, maxWidth)
                    localWidth = resetWidth
                    onWidthCommit(resetWidth)
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-24).dp)
                    .zIndex(1f)
            )
        }

        if (showRightHandle) {
            ResizeHandle(
                isDragging = activeHandle == ActiveResizeHandle.Right,
                color = borderColor,
                onDragStart = {
                    dragStartWidth = displayWidth
                    activeHandle = ActiveResizeHandle.Right
                },
                onDragDeltaWindow = { deltaPx ->
                    val deltaDp = deltaPx.x / density.density
                    localWidth = (dragStartWidth + deltaDp * widthMultiplier)
                        .coerceIn(minWidth, maxWidth)
                },
                onDragEnd = {
                    activeHandle = ActiveResizeHandle.None
                    onWidthCommit(localWidth.coerceIn(minWidth, maxWidth))
                },
                onDoubleTap = {
                    val resetWidth = DefaultSettings.WIDGET_WIDTH.coerceIn(minWidth, maxWidth)
                    localWidth = resetWidth
                    onWidthCommit(resetWidth)
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 24.dp)
                    .zIndex(1f)
            )
        }

        ResizeHandle(
            isDragging = activeHandle == ActiveResizeHandle.Bottom,
            color = borderColor,
            onDragStart = {
                dragStartHeight = displayHeight
                activeHandle = ActiveResizeHandle.Bottom
            },
            onDragDeltaWindow = { deltaPx ->
                val deltaDp = deltaPx.y / density.density
                localHeight = (dragStartHeight + deltaDp)
                    .coerceIn(minHeight, maxHeight)
            },
            onDragEnd = {
                activeHandle = ActiveResizeHandle.None
                onHeightCommit(localHeight.coerceIn(minHeight, maxHeight))
            },
            onDoubleTap = {
                val resetHeight = DefaultSettings.WIDGET_HEIGHT.coerceIn(minHeight, maxHeight)
                localHeight = resetHeight
                onHeightCommit(resetHeight)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 24.dp)
                .zIndex(1f)
        )
    }
}

@Composable
private fun ResizeHandle(
    isDragging: Boolean,
    color: Color,
    onDragStart: () -> Unit,
    onDragDeltaWindow: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragDeltaWindow by rememberUpdatedState(onDragDeltaWindow)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDoubleTap by rememberUpdatedState(onDoubleTap)

    val handleSize by animateDpAsState(
        targetValue = if (isDragging) 32.dp else 24.dp,
        label = "resizeHandleSize"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .onGloballyPositioned { coords = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { currentOnDoubleTap() }
                )
            }
            .pointerInput(Unit) {
                var startWindowPos: Offset? = null
                detectDragGestures(
                    onDragStart = { startLocal ->
                        val c = coords
                        startWindowPos = if (c != null && c.isAttached) c.localToWindow(startLocal) else null
                        currentOnDragStart()
                    },
                    onDragEnd = {
                        startWindowPos = null
                        currentOnDragEnd()
                    },
                    onDragCancel = {
                        startWindowPos = null
                        currentOnDragEnd()
                    },
                    onDrag = { change, _ ->
                        val start = startWindowPos ?: return@detectDragGestures
                        val c = coords ?: return@detectDragGestures
                        if (!c.isAttached) return@detectDragGestures
                        val current = c.localToWindow(change.position)
                        change.consume()
                        currentOnDragDeltaWindow(current - start)
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .size(handleSize)
                .background(
                    color = color,
                    shape = CircleShape
                )
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}