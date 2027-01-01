package com.geecee.escapelauncher.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.test.filters.SdkSuppress
import com.geecee.escapelauncher.core.navigation.AppNavKey
import com.geecee.escapelauncher.core.theme.motion.enterTransition
import com.geecee.escapelauncher.core.theme.motion.exitTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented predictive-back tests driving a real Navigation 3 [NavDisplay] wrapped in
 * [ScreenSurface] destinations.
 */
@SdkSuppress(minSdkVersion = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class ScreenSurfacePredictiveBackTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val backStack = mutableStateListOf<NavKey>()
    private var screenWidth = 0
    private var screenHeight = 0

    @Before
    fun setUp() {
        backStack.clear()
        backStack.add(AppNavKey.Home)
        backStack.add(AppNavKey.Settings.MainSettingsPage)

        composeRule.setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Red)
            ) {
                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.fillMaxSize(),
                    onBack = { backStack.removeLastOrNull() },
                    entryProvider = entryProvider {
                        entry<AppNavKey.Home> { key ->
                            ScreenSurface(
                                key = key,
                                backStack = backStack,
                                backgroundColor = null
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White)
                                )
                            }
                        }
                        entry<AppNavKey.Settings.MainSettingsPage> { key ->
                            ScreenSurface(
                                key = key,
                                backStack = backStack,
                                backgroundColor = null
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White)
                                )
                            }
                        }
                    },
                    transitionSpec = { enterTransition() },
                    popTransitionSpec = { exitTransition() },
                    predictivePopTransitionSpec = { exitTransition() }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        val bounds = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        screenWidth = bounds.width.toInt()
        screenHeight = bounds.height.toInt()
        assertTrue("Expected a non-empty test screen", screenWidth > 0 && screenHeight > 0)
    }

    @Test
    fun gestureDimsRevealedScreenAndCancelPlusSecondGestureRestoresRegression() {
        assertBright(pixelAt(capturePixels(), 0.2f, 0.5f))
        assertEquals(2, backStack.size)

        dispatchBackStarted()
        dispatchBackProgressed(0.5f)
        advanceTime(600)

        val duringGesture = capturePixels()
        assertDimmed(
            "Revealed screen should be dimmed during the predictive back gesture",
            pixelAt(duringGesture, 0.2f, 0.5f)
        )
        assertEquals(2, backStack.size)

        dispatchBackCancelled()
        advanceTime(1200)

        val afterCancel = capturePixels()
        assertBright(pixelAt(afterCancel, 0.2f, 0.5f))
        assertBright(pixelAt(afterCancel, 0.5f, 0.5f))
        assertEquals(2, backStack.size)

        // Regression check: a second gesture after cancelling must dim the revealed screen again
        dispatchBackStarted()
        dispatchBackProgressed(0.5f)
        advanceTime(600)

        val secondGesture = capturePixels()
        assertDimmed(
            "Revealed screen should be dimmed again on a second gesture after cancel",
            pixelAt(secondGesture, 0.2f, 0.5f)
        )

        dispatchBackCancelled()
        advanceTime(1200)
        assertBright(pixelAt(capturePixels(), 0.5f, 0.5f))
    }

    @Test
    fun commitRemovesDimAndLeavesRevealedRootSquare() {
        dispatchBackStarted()
        dispatchBackProgressed(0.5f)
        advanceTime(600)
        assertDimmed(
            "Revealed screen should be dimmed before committing the gesture",
            pixelAt(capturePixels(), 0.2f, 0.5f)
        )

        dispatchBackCompleted()
        advanceTime(1500)

        assertEquals(listOf<NavKey>(AppNavKey.Home), backStack.toList())
        val afterCommit = capturePixels()
        assertBright(pixelAt(afterCommit, 0.5f, 0.5f))
        assertBright(pixelAt(afterCommit, 0.2f, 0.5f))
        // Top-left corner must be square (not showing the red backdrop through a rounded clip)
        assertBright(cornerPixel(afterCommit))
    }

    private fun capturePixels(): Bitmap =
        composeRule.onRoot().captureToImage().asAndroidBitmap()

    private fun pixelAt(bitmap: Bitmap, xFraction: Float, yFraction: Float): Int {
        val x = (bitmap.width * xFraction).toInt().coerceIn(0, bitmap.width - 1)
        val y = (bitmap.height * yFraction).toInt().coerceIn(0, bitmap.height - 1)
        return bitmap.getPixel(x, y)
    }

    private fun cornerPixel(bitmap: Bitmap): Int =
        bitmap.getPixel(1.coerceAtMost(bitmap.width - 1), 1.coerceAtMost(bitmap.height - 1))

    private fun advanceTime(millis: Long) {
        composeRule.mainClock.advanceTimeBy(millis)
        composeRule.waitForIdle()
    }

    private fun dispatchBackStarted() {
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.dispatchOnBackStarted(
                backEvent(progress = 0f)
            )
        }
    }

    private fun dispatchBackProgressed(progress: Float) {
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.dispatchOnBackProgressed(
                backEvent(progress)
            )
        }
    }

    private fun dispatchBackCancelled() {
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.dispatchOnBackCancelled()
        }
    }

    private fun dispatchBackCompleted() {
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun backEvent(progress: Float) = BackEventCompat(
        touchX = 0f,
        touchY = 100f,
        progress = progress,
        swipeEdge = BackEventCompat.EDGE_LEFT
    )

    private fun assertBright(pixel: Int) {
        val red = AndroidColor.red(pixel)
        val green = AndroidColor.green(pixel)
        val blue = AndroidColor.blue(pixel)
        assertTrue(
            "Expected bright white pixel, got r=$red g=$green b=$blue",
            red >= 235 && green >= 235 && blue >= 235
        )
    }

    private fun assertDimmed(message: String, pixel: Int) {
        val red = AndroidColor.red(pixel)
        val green = AndroidColor.green(pixel)
        val blue = AndroidColor.blue(pixel)
        val isDimmed = red in 110..205 &&
            green in 110..205 &&
            blue in 110..205 &&
            (maxOf(red, green, blue) - minOf(red, green, blue)) <= 12
        assertTrue(
            "$message, got r=$red g=$green b=$blue",
            isDimmed
        )
    }
}
