package com.geecee.escapelauncher.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavKey
import com.geecee.escapelauncher.core.navigation.AppNavKey

private const val DEPTH_CORNER_RADIUS_DP = 32f
private const val DEPTH_DIM_ALPHA = 0.4f
private const val DEPTH_ANIMATION_DURATION_MS = 400

/**
 * Returns true for the top-level launcher destinations that should only render depth effects
 * (rounded corners and dimming) when another non-root screen is revealed behind them.
 */
fun isMainRootRoute(key: NavKey?): Boolean =
    key is AppNavKey.Home || key is AppNavKey.Onboarding

/**
 * Wraps a navigation destination to render the predictive-back "rounded window" depth effect.
 *
 * The outgoing screen is clipped to rounded corners while it is not resumed, and a revealed
 * screen behind another destination is dimmed and clipped. Main root routes keep these effects off
 * unless they are revealed behind a non-root destination.
 *
 * @param key The navigation key of the destination rendered inside this surface
 * @param backStack The current navigation back stack, used to identify the revealed screen
 * @param modifier The modifier to apply to the root container
 * @param backgroundColor Optional background painted behind the content; pass null for transparent
 * screens such as the wallpaper launcher home screen
 * @param content The destination content
 */
@Composable
fun ScreenSurface(
    key: NavKey,
    backStack: List<NavKey>,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = MaterialTheme.colorScheme.background,
    content: @Composable () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val previousKey = backStack.getOrNull(backStack.lastIndex - 1)
    val isMainRootScreen = isMainRootRoute(key)
    val hasVisibleNonMainRootScreen = backStack.any { !isMainRootRoute(it) }
    val shouldRunDepthEffects = !isMainRootScreen || hasVisibleNonMainRootScreen
    val shouldDim = previousKey == key

    val targetCornerRadius =
        if (shouldRunDepthEffects && !isResumed) DEPTH_CORNER_RADIUS_DP else 0f
    val cornerRadius by animateFloatAsState(
        targetValue = targetCornerRadius,
        animationSpec = tween(
            durationMillis = DEPTH_ANIMATION_DURATION_MS,
            easing = FastOutSlowInEasing
        ),
        label = "screenCornerRadius"
    )

    val dimAlpha by animateFloatAsState(
        targetValue = if (shouldRunDepthEffects && shouldDim) DEPTH_DIM_ALPHA else 0f,
        animationSpec = tween(
            durationMillis = DEPTH_ANIMATION_DURATION_MS,
            easing = FastOutSlowInEasing
        ),
        label = "screenDimAlpha"
    )

    val shouldClip = shouldRunDepthEffects && cornerRadius > 0.5f

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                if (shouldRunDepthEffects) {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                if (shouldClip) {
                    shape = RoundedCornerShape(cornerRadius.dp)
                    clip = true
                } else {
                    clip = false
                }
            }
            .then(
                if (backgroundColor != null) {
                    Modifier.background(backgroundColor)
                } else {
                    Modifier
                }
            )
    ) {
        content()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = dimAlpha }
                .background(Color.Black)
        )
    }
}
