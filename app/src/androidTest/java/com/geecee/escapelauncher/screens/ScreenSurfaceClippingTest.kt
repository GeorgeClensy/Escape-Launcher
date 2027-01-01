package com.geecee.escapelauncher.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavKey
import androidx.test.filters.SdkSuppress
import com.geecee.escapelauncher.core.navigation.AppNavKey
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Direct lifecycle/clipping tests for [ScreenSurface], isolating the rounded-corner clip and the
 * main-root restriction from navigation transition geometry.
 */
@SdkSuppress(minSdkVersion = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class ScreenSurfaceClippingTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class TestLifecycleOwner(initialState: Lifecycle.State) : LifecycleOwner {
        val registry: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry

        init {
            registry.currentState = initialState
        }
    }

    @Test
    fun nonRootScreenIsSquareWhenResumedAndRoundedWhenPaused() {
        val owner = setSurfaceContent(
            key = AppNavKey.Settings.MainSettingsPage,
            backStack = listOf(AppNavKey.Home, AppNavKey.Settings.MainSettingsPage),
            initialState = Lifecycle.State.RESUMED
        )

        val resumed = capturePixels()
        assertWhite(cornerPixel(resumed))
        assertWhite(pixelAt(resumed, 0.5f, 0.5f))

        setLifecycleState(owner, Lifecycle.State.STARTED)
        val paused = capturePixels()
        assertRed(cornerPixel(paused))
        assertWhite(pixelAt(paused, 0.5f, 0.5f))

        setLifecycleState(owner, Lifecycle.State.RESUMED)
        val resumedAgain = capturePixels()
        assertWhite(cornerPixel(resumedAgain))
        assertWhite(pixelAt(resumedAgain, 0.5f, 0.5f))
    }

    @Test
    fun mainRootScreenNeverRoundsOrDimsByItself() {
        val owner = setSurfaceContent(
            key = AppNavKey.Home,
            backStack = listOf(AppNavKey.Home),
            initialState = Lifecycle.State.RESUMED
        )

        val resumed = capturePixels()
        assertWhite(cornerPixel(resumed))
        assertWhite(pixelAt(resumed, 0.5f, 0.5f))

        setLifecycleState(owner, Lifecycle.State.STARTED)
        val paused = capturePixels()
        assertWhite(cornerPixel(paused))
        assertWhite(pixelAt(paused, 0.5f, 0.5f))
    }

    @Test
    fun mainRootScreenRevealedBehindNonRootScreenIsRoundedAndDimmedWhenPaused() {
        val owner = setSurfaceContent(
            key = AppNavKey.Home,
            backStack = listOf(AppNavKey.Home, AppNavKey.Settings.MainSettingsPage),
            initialState = Lifecycle.State.RESUMED
        )

        // Resumed revealed root stays square (unclipped), dimmed as the revealed screen behind settings
        val resumed = capturePixels()
        assertDimmed(cornerPixel(resumed))
        assertDimmed(pixelAt(resumed, 0.5f, 0.5f))

        setLifecycleState(owner, Lifecycle.State.STARTED)
        val paused = capturePixels()
        assertRed(cornerPixel(paused))
        assertDimmed(pixelAt(paused, 0.5f, 0.5f))
    }

    private fun setSurfaceContent(
        key: NavKey,
        backStack: List<NavKey>,
        initialState: Lifecycle.State
    ): TestLifecycleOwner {
        val owner = TestLifecycleOwner(initialState)
        composeRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red)
                ) {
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
            }
        }
        composeRule.waitForIdle()
        return owner
    }

    private fun setLifecycleState(owner: TestLifecycleOwner, state: Lifecycle.State) {
        composeRule.runOnUiThread {
            owner.registry.currentState = state
        }
        composeRule.waitForIdle()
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

    private fun assertWhite(pixel: Int) {
        val red = AndroidColor.red(pixel)
        val green = AndroidColor.green(pixel)
        val blue = AndroidColor.blue(pixel)
        assertTrue(
            "Expected white pixel, got r=$red g=$green b=$blue",
            red >= 235 && green >= 235 && blue >= 235
        )
    }

    private fun assertRed(pixel: Int) {
        val red = AndroidColor.red(pixel)
        val green = AndroidColor.green(pixel)
        val blue = AndroidColor.blue(pixel)
        assertTrue(
            "Expected red backdrop pixel, got r=$red g=$green b=$blue",
            red >= 200 && green <= 60 && blue <= 60
        )
    }

    private fun assertDimmed(pixel: Int) {
        val red = AndroidColor.red(pixel)
        val green = AndroidColor.green(pixel)
        val blue = AndroidColor.blue(pixel)
        val isDimmed = red in 110..205 &&
            green in 110..205 &&
            blue in 110..205 &&
            (maxOf(red, green, blue) - minOf(red, green, blue)) <= 12
        assertTrue(
            "Expected 40% dimmed white pixel, got r=$red g=$green b=$blue",
            isDimmed
        )
    }
}
