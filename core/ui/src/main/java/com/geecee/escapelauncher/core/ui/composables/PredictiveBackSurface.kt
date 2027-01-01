package com.geecee.escapelauncher.core.ui.composables

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private const val OVERLAY_REST_SCALE = 1f
private const val OVERLAY_DISMISSED_SCALE = 0.92f
private const val OVERLAY_DISMISSED_TRANSLATION_FRACTION = 0.08f
private const val OVERLAY_CORNER_RADIUS_DP = 32f

/**
 * Wraps a full-screen overlay (outside navigation destinations) with a progress-scrubbed
 * predictive-back window effect.
 *
 * On Android 14+ the back gesture scrubs the surface's scale, downward translation and corner
 * radius. Releasing cancels back to rest; completing commits by animating fully out before
 * invoking [onBack]. On older versions a standard [BackHandler] invokes [onBack].
 *
 * @param onBack Called when the back gesture completes
 * @param modifier The modifier to apply to the root container
 * @param content The overlay content
 */
@Composable
fun PredictiveBackSurface(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val currentOnBack by rememberUpdatedState(onBack)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        PredictiveBackHandler { backEvents ->
            progress.snapTo(0f)
            try {
                backEvents.collect { event ->
                    progress.snapTo(event.progress.coerceIn(0f, 1f))
                }
                // Gesture completed: finish the dismiss animation before removing the overlay
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                )
                currentOnBack()
            } catch (e: CancellationException) {
                // Gesture cancelled: animate back to rest; the handler job is already cancelled
                scope.launch {
                    progress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    )
                }
                throw e
            }
        }
    } else {
        BackHandler {
            currentOnBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = progress.value
                val scale = lerp(OVERLAY_REST_SCALE, OVERLAY_DISMISSED_SCALE, p)
                scaleX = scale
                scaleY = scale
                translationY = lerp(0f, size.height * OVERLAY_DISMISSED_TRANSLATION_FRACTION, p)
                val cornerRadius = if (p > 0f) OVERLAY_CORNER_RADIUS_DP.dp * p else null
                if (cornerRadius != null) {
                    shape = RoundedCornerShape(cornerRadius)
                    clip = true
                } else {
                    clip = false
                }
            }
    ) {
        content()
    }
}
