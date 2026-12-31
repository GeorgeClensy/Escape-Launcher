package com.geecee.escapelauncher.feature.settings.theme

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.common.DefaultSettings.NIGHT_MODE_DARK
import com.geecee.escapelauncher.core.common.DefaultSettings.NIGHT_MODE_SYNC
import com.geecee.escapelauncher.core.theme.ThemeViewModel
import com.geecee.escapelauncher.core.theme.colours.AppColourScheme
import com.geecee.escapelauncher.core.theme.colours.resolveColorScheme
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.EscapeHeader
import com.geecee.escapelauncher.core.ui.composables.EscapeSubhead
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsNavigationItem
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSingleChoiceSegmentedButtons
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSmallSpacer
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSpacer
import com.geecee.escapelauncher.core.ui.utils.toAndroidColor
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Theme options in settings
 *
 * @param goBack When back button is pressed
 */
@Composable
fun ThemeOptions(
    goBack: () -> Unit, themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val modeChanged = remember { mutableStateOf(false) }
    val scheme by themeViewModel.theme.collectAsState()
    val showWallpaper by themeViewModel.showWallpaper.collectAsState(initial = false)
    val blackBackground by themeViewModel.blackBackground.collectAsState(initial = false)
    val nightMode by themeViewModel.nightMode.collectAsState(initial = NIGHT_MODE_SYNC)

    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (nightMode) {
        0 -> isSystemDark
        1 -> true
        2 -> false
        else -> isSystemDark
    }

    val currentBackground = remember(scheme, isDark, blackBackground) {
        if (blackBackground) {
            Color.Black
        } else {
            scheme.resolveColorScheme(context, isDark).background
        }
    }

    val selectableThemes = remember(showWallpaper) {
        AppColourScheme.selectableThemes.filter { themeOption ->
            when (themeOption) {
                AppColourScheme.MONOCHROME -> !showWallpaper
                AppColourScheme.WALLPAPER -> showWallpaper && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1
                AppColourScheme.SYSTEM -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !showWallpaper
                else -> true
            }
        }
    }

    LaunchedEffect(showWallpaper, scheme, selectableThemes) {
        if (modeChanged.value) {
            if (showWallpaper && selectableThemes.contains(AppColourScheme.WALLPAPER)) {
                coroutineScope {
                    delay(200.milliseconds)
                    themeViewModel.setTheme(AppColourScheme.WALLPAPER)
                }
            } else if (!selectableThemes.contains(scheme)) {
                coroutineScope {
                    delay(200.milliseconds)
                    themeViewModel.setTheme(AppColourScheme.ESCAPE_THEME)
                }
            }

            modeChanged.value = false
        }
    }

    val backgroundSelectedIndex = when {
        showWallpaper -> 2
        blackBackground -> 1
        else -> 0
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {

            item(key = "header") {
                EscapeHeader(goBack = goBack, title = stringResource(R.string.theme))
            }

            item(key = "background_header") {
                EscapeSubhead(
                    title = stringResource(R.string.background),
                    topPadding = 0.dp
                )
            }

            item(key = "background_segmented_button") {
                val backgroundOptions = listOf(
                    stringResource(R.string.colourful),
                    stringResource(R.string.pitch_black),
                    stringResource(R.string.wallpaper)
                )

                SettingsSingleChoiceSegmentedButtons(
                    label = "",
                    options = backgroundOptions,
                    selectedIndex = backgroundSelectedIndex,
                    onSelectedIndexChange = { index ->
                        when (index) {
                            0 -> themeViewModel.setBackgroundMode(
                                showWallpaper = false, blackBackground = false
                            ) // Colorful
                            1 -> themeViewModel.setBackgroundMode(
                                showWallpaper = false, blackBackground = true
                            )  // Pitch Black
                            2 -> themeViewModel.setBackgroundMode(
                                showWallpaper = true, blackBackground = false
                            )  // Wallpaper
                        }

                        if (index != backgroundSelectedIndex) { // This is just so if you tap wallpaper when on wallpaper and change the theme, it doesn't get set back to wallpaper theme for example
                            modeChanged.value = true
                        }
                    },
                    isTopOfGroup = true,
                    isBottomOfGroup = showWallpaper
                )
            }

            item(key = "match_wallpaper_button") {
                AnimatedVisibility(
                    visible = !showWallpaper,
                    enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                    exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
                ) {

                    SettingsNavigationItem(
                        label = stringResource(R.string.match_system_wallpaper),
                        isTopOfGroup = false,
                        isBottomOfGroup = true,
                        onClick = {
                            themeViewModel.setWallpaper(currentBackground.toAndroidColor())
                        },
                        diagonalArrow = true
                    )
                }
            }

            item(key = "colours_header") {
                EscapeSubhead(title = stringResource(R.string.colours))
            }

            item(key = "nightmode_segmented_button") {
                val nightModeOptions = listOf(
                    stringResource(R.string.system),
                    stringResource(R.string.dark),
                    stringResource(R.string.light)
                )

                SettingsSingleChoiceSegmentedButtons(
                    label = "",
                    options = nightModeOptions,
                    selectedIndex = if(blackBackground) NIGHT_MODE_DARK else nightMode,
                    onSelectedIndexChange = { index ->
                        themeViewModel.setNightMode(index)
                    },
                    isTopOfGroup = true,
                    isBottomOfGroup = true,
                    enabled = !blackBackground
                )
            }

            item {
                SettingsSmallSpacer()
            }

            itemsIndexed(selectableThemes, key = { _, theme -> theme.id }) { index, themeOption ->
                val isSelected = scheme == themeOption

                ThemeCard(
                    scheme = themeOption,
                    isSelected = isSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    isTopOfGroup = index == 0,
                    isBottomOfGroup = index == selectableThemes.size - 1,
                    onClick = {
                        themeViewModel.setTheme(themeOption)
                    },
                    isDark = isDark
                )
            }

            item(key = "spacer_bottom1") { SettingsSpacer() }
            item(key = "spacer_bottom2") { SettingsSpacer() }
        }
    }
}