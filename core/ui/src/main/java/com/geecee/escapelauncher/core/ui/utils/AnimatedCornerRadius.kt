package com.geecee.escapelauncher.core.ui.utils

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun rememberAnimatedCornerShape(
    interactionSource: InteractionSource,
    defaultRadius: Dp = 24.dp,
    pressedRadius: Dp = 48.dp,
    minMorphDuration: Duration = 200.milliseconds,
    enterSpec: FiniteAnimationSpec<Dp> = tween(200, easing = FastOutSlowInEasing),
    exitSpec: FiniteAnimationSpec<Dp> = tween(350, easing = EaseOutCubic),
): RoundedCornerShape {
    val isPressed by interactionSource.collectIsPressedAsState()
    var isHoldingMorph by remember { mutableStateOf(false) }

    LaunchedEffect(interactionSource) {
        var holdJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    holdJob?.cancel()
                    isHoldingMorph = true
                    holdJob = this@LaunchedEffect.launch {
                        delay(minMorphDuration)
                        isHoldingMorph = false
                    }
                }
                is PressInteraction.Cancel -> {
                    holdJob?.cancel()
                    isHoldingMorph = false
                }
            }
        }
    }

    val isMorphed = isPressed || isHoldingMorph
    val transition = updateTransition(targetState = isMorphed, label = "CornerShapeTransition")

    val animatedRadius by transition.animateDp(
        transitionSpec = { if (targetState) enterSpec else exitSpec },
        label = "AnimatedCornerRadius"
    ) { morphed ->
        if (morphed) pressedRadius else defaultRadius
    }

    return RoundedCornerShape(animatedRadius)
}