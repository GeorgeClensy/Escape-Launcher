package com.geecee.escapelauncher.feature.newwidgets.options

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.geecee.escapelauncher.core.common.DefaultSettings

private enum class ActiveResizeHandle { None, Left, Right, Bottom }

@Composable
internal fun ResizableWidgetBox(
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
internal fun ResizeHandle(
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
