package com.geecee.escapelauncher.feature.newwidgets.options

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun WallpaperCutoutBackground(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    showWallpaper: Boolean,
    showWallpaperCutout: Boolean,
    backProgress: Float,
    previewCornerRadius: Dp,
    previewItemKey: String = "widget_renderer"
) {
    val safeDrawing = WindowInsets.safeDrawing
    val backgroundColor = MaterialTheme.colorScheme.background
    val previewFallbackColor =
        MaterialTheme.colorScheme.surfaceContainerHigh // tweak this to whatever colour you want
    val useWallpaperCutout = showWallpaper && showWallpaperCutout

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

    Box(modifier = modifier.fillMaxSize()) {
        if (showWallpaper) {
            // Makes the wallpaper cutout
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawBehind {
                        drawRect(color = backgroundColor)

                        val previewItem =
                            listState.layoutInfo.visibleItemsInfo.find { it.key == previewItemKey }

                        if (previewItem != null) {
                            val leftSafePx = safeDrawing.getLeft(this, layoutDirection).toFloat()
                            val rightSafePx = safeDrawing.getRight(this, layoutDirection).toFloat()
                            val horizontalInset = 20.dp.toPx()

                            val rectTopLeft = Offset(
                                x = leftSafePx + horizontalInset,
                                y = previewItem.offset.toFloat()
                            )
                            val rectSize = Size(
                                width = (size.width - leftSafePx - rightSafePx - horizontalInset * 2).coerceAtLeast(0f),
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
    }
}
