package com.geecee.escapelauncher.core.ui.utils

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalFoundationStyleApi::class)
fun Modifier.bouncyPress(
    interactionSource: MutableInteractionSource,
    scaleDown: Float = 0.9f,
    minPressDuration: Duration = 200.milliseconds,
    animationSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
) = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    var isAnimatingClick by remember { mutableStateOf(false) }

    LaunchedEffect(interactionSource) {
        var holdJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    holdJob?.cancel()
                    isAnimatingClick = true
                    holdJob = this@LaunchedEffect.launch {
                        delay(minPressDuration)
                        isAnimatingClick = false
                    }
                }
                is PressInteraction.Cancel -> {
                    holdJob?.cancel()
                    isAnimatingClick = false
                }
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed || isAnimatingClick) scaleDown else 1f,
        animationSpec = animationSpec,
        label = "bouncy_scale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}