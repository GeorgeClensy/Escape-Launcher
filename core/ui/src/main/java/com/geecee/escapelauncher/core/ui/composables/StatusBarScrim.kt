package com.geecee.escapelauncher.core.ui.composables

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.geecee.escapelauncher.core.theme.motion.TRANSITION_DURATION
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.to

@Composable
fun StatusBarScrim(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyguardManager = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    }

    var waitingForUnlock by remember { mutableStateOf(false) }
    var resumeFromUnlock by remember { mutableStateOf(false) }
    var resumeFromStop by remember { mutableStateOf(false) }
    val alpha = remember { Animatable(0f) }

    val scrimBrush = remember {
        Brush.verticalGradient(
            0.00f to Color.Black.copy(alpha = 0.28f),
            0.20f to Color.Black.copy(alpha = 0.16f),
            0.40f to Color.Black.copy(alpha = 0.08f),
            0.60f to Color.Black.copy(alpha = 0.03f),
            0.80f to Color.Black.copy(alpha = 0.008f),
            1.00f to Color.Black.copy(alpha = 0f),
        )
    }

    // Track lock/unlock without hiding while the screen-off animation is still playing
    DisposableEffect(context, lifecycleOwner) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        // Only remember that we're locking; don't hide yet to avoid flicker
                        resumeFromUnlock = true
                    }
                    Intent.ACTION_USER_PRESENT -> {
                        waitingForUnlock = false
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    // Screen is actually off (or launcher is fully covered) — safe to snap now
                    waitingForUnlock = true
                    resumeFromStop = true
                }
                Lifecycle.Event.ON_RESUME -> {
                    // Also covers "Screen lock: None", where ACTION_USER_PRESENT may not fire
                    if (waitingForUnlock && !keyguardManager.isKeyguardLocked) {
                        waitingForUnlock = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            context.unregisterReceiver(receiver)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(visible, waitingForUnlock) {
        when {
            waitingForUnlock -> {
                alpha.snapTo(0f)
            }
            !visible -> {
                resumeFromUnlock = false
                resumeFromStop = false
                alpha.animateTo(0f, tween(150))
            }
            else -> {
                val delayMs = when {
                    resumeFromUnlock -> 400L
                    resumeFromStop -> 200L
                    else -> TRANSITION_DURATION.toLong()
                }
                delay(delayMs.milliseconds)
                resumeFromUnlock = false
                resumeFromStop = false
                alpha.animateTo(1f, tween(1000))
            }
        }
    }

    val statusBarHeight = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toDp()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(statusBarHeight + 64.dp)
            .graphicsLayer { this.alpha = alpha.value }
            .background(brush = scrimBrush)
    )
}