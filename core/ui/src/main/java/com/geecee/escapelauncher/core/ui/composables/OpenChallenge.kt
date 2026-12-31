package com.geecee.escapelauncher.core.ui.composables

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.ui.utils.MorphShape
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenChallenge(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    durationSeconds: Int = DefaultSettings.OPEN_CHALLENGE_DURATION,
    shapes: List<RoundedPolygon> = listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.SoftBurst,
        MaterialShapes.Cookie6Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Cookie4Sided,
    ),
    openApp: () -> Unit,
    goBack: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    val steps = listOf("5", "4", "3", "2", "1")
    val shapeSize = 200.dp
    val minScale = 0.75f

    val gapDurationMs = 1000L
    val totalDurationMs = durationSeconds.coerceAtLeast(DefaultSettings.OPEN_CHALLENGE_DURATION) * 1000L
    val stepDurationMs = totalDurationMs / steps.size
    val holdDurationMs = (stepDurationMs - gapDurationMs).coerceAtLeast(1000L)

    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var showText by rememberSaveable { mutableStateOf(true) }
    var isExpanding by rememberSaveable { mutableStateOf(false) }

    val safeShapes = remember(shapes) {
        shapes.ifEmpty { listOf(MaterialShapes.Cookie9Sided) }
    }
    var fromShapeIndex by remember { mutableIntStateOf(stepIndex) }
    var toShapeIndex by remember { mutableIntStateOf(stepIndex) }
    val morphProgress = remember { Animatable(1f) }
    val rotation = remember { Animatable(stepIndex * 90f) }
    val scale = remember { Animatable(1f) }

    val morph = remember(fromShapeIndex, toShapeIndex, safeShapes) {
        Morph(
            start = safeShapes[fromShapeIndex % safeShapes.size],
            end = safeShapes[toShapeIndex % safeShapes.size]
        )
    }

    val buttonAlpha by animateFloatAsState(
        targetValue = if (isExpanding) 0f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "backButtonAlpha"
    )

    BackHandler {
        goBack()
    }

    LaunchedEffect(Unit) {
        if (isExpanding) return@LaunchedEffect

        while (stepIndex < steps.size - 1) {
            if (showText) {
                delay(holdDurationMs.milliseconds)
                showText = false
            }

            delay(gapDurationMs.milliseconds)
            stepIndex++
            showText = true
            if (enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }

        // Final step ("1"): hold, then fade out the number as the shape zooms to fill the screen
        if (showText) {
            delay(holdDurationMs.milliseconds)
            showText = false
        }
        isExpanding = true
    }

    // Morph, rotate, and bounce back out on each step, then slowly shrink toward the next one
    LaunchedEffect(stepIndex, isExpanding) {
        if (isExpanding || stepIndex >= steps.size) return@LaunchedEffect

        if (stepIndex == toShapeIndex) {
            val remainingMs = (if (showText) stepDurationMs else gapDurationMs).toInt()
            scale.animateTo(
                targetValue = minScale,
                animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing)
            )
            return@LaunchedEffect
        }

        fromShapeIndex = toShapeIndex
        toShapeIndex = stepIndex
        morphProgress.snapTo(0f)

        val morphSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessVeryLow
        )
        val bounceOutSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )

        coroutineScope {
            launch { morphProgress.animateTo(1f, morphSpec) }
            launch { rotation.animateTo(stepIndex * 90f, morphSpec) }
            launch {
                scale.animateTo(1f, bounceOutSpec)
                scale.animateTo(
                    targetValue = minScale,
                    animationSpec = tween(
                        durationMillis = (holdDurationMs + 200L).toInt(),
                        easing = LinearEasing
                    )
                )
            }
        }
    }

    val currentText = if (stepIndex < steps.size) steps[stepIndex] else ""
    val shapeColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(0f, Float.POSITIVE_INFINITY)
                )
            )
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        // Account for concave valleys on bumpy shapes (~0.65 inner radius) so all corners get covered
        val targetExpandScale = (hypot(maxWidth.value, maxHeight.value) / shapeSize.value) * 1.75f
        val currentTargetExpandScale by rememberUpdatedState(targetExpandScale)

        LaunchedEffect(isExpanding) {
            if (!isExpanding) return@LaunchedEffect

            val expandSpec = tween<Float>(
                durationMillis = 850,
                easing = CubicBezierEasing(0.45f, 0f, 0.2f, 1f)
            )
            coroutineScope {
                launch { scale.animateTo(currentTargetExpandScale, expandSpec) }
                launch { rotation.animateTo(rotation.value + 150f, expandSpec) }
            }

            if (enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            delay(100.milliseconds)
            openApp()
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(shapeSize)
                    // Draw above the back button while zooming out to cover the screen
                    .zIndex(if (isExpanding) 1f else 0f),
                contentAlignment = Alignment.Center
            ) {
                // Only rotate/morph/scale the background layer so the number stays upright & full-size
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            rotationZ = rotation.value
                            shape = MorphShape(morph, morphProgress.value)
                            clip = true
                        }
                        .background(shapeColor)
                )

                Column {
                AnimatedVisibility(
                    visible = showText,
                    enter = fadeIn(animationSpec = tween(durationMillis = 1000)),
                    exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = if (stepIndex == steps.lastIndex) 350 else 1000
                        )
                    )
                ) {
                    Text(
                        text = currentText,
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center
                    )
                }
                    }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (enabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    goBack()
                },
                enabled = !isExpanding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    contentColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .height(75.dp)
                    .aspectRatio(1.5f)
                    .graphicsLayer { alpha = buttonAlpha }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Go back"
                )
            }
        }
    }
}