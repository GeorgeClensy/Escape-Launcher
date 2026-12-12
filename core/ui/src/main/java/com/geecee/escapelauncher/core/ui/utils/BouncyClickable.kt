package com.geecee.escapelauncher.core.ui.utils

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    scaleDown: Float = 0.9f,
    interactionSource: MutableInteractionSource? = null,
    animationSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow
    ),
    onLongClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onClick: () -> Unit
) = composed {
    val actualInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by actualInteractionSource.collectIsPressedAsState()
    var isAnimatingClick by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = if (isPressed || isAnimatingClick) scaleDown else 1f,
        animationSpec = animationSpec,
        label = "bouncy_scale"
    )

    this
        .combinedClickable(
            interactionSource = actualInteractionSource,
            indication = null,
            enabled = enabled,
            onLongClick = onLongClick,
            onDoubleClick = onDoubleClick,
            onClick = {
                isAnimatingClick = true
                onClick()
                scope.launch {
                    delay(200.milliseconds)
                    isAnimatingClick = false
                }

            })
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}
