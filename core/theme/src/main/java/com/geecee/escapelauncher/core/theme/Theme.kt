package com.geecee.escapelauncher.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.theme.colours.AppColourScheme
import com.geecee.escapelauncher.core.theme.colours.darkSchemeEscapeTheme
import com.geecee.escapelauncher.core.theme.colours.resolveColorScheme
import com.geecee.escapelauncher.core.theme.type.GoogleSansFlexRounded
import com.geecee.escapelauncher.core.theme.type.escapeType
import com.geecee.escapelauncher.core.theme.type.getFontFamily

@Composable
fun EscapeTheme(
    theme: AppColourScheme? = null,
    fontName: String? = null,
    themeViewModel: ThemeViewModel = hiltViewModel(),
    content: @Composable (() -> Unit)
) {
    val context = LocalContext.current
    val colorScheme by themeViewModel.theme.collectAsState(AppColourScheme.ESCAPE_THEME)
    val blackBackground by themeViewModel.blackBackground.collectAsState(initial = false)
    val nightMode by themeViewModel.nightMode.collectAsState(initial = 0)
    val font by themeViewModel.font.collectAsState("Google Sans Flex") // Must match DefaultSettings.FONT

    val fontFamily = if(font != "System" && font != "Google Sans Flex") {
        remember(fontName, font) {
            getFontFamily(
                context = context,
                fontName = fontName ?: font
            )
        }
    }
    else if (font == "Google Sans Flex") {
        GoogleSansFlexRounded
    }
    else {
        FontFamily.Default
    }
    val typography = remember(fontFamily) { escapeType(fontFamily) }

    // Generating a scheme from a seed walks ~50 HCT colours; only redo it when the input changes
    val selectedScheme = theme ?: colorScheme
    val isDark = isSystemInDarkTheme()
    val resolvedColorScheme = remember(selectedScheme, isDark, blackBackground, nightMode) {
        val shouldBeDark = when(nightMode) {
            0 -> isDark
            1 -> true
            2 -> false
            else -> isDark
        }

        val scheme = selectedScheme.resolveColorScheme(context, shouldBeDark || blackBackground)
        if (blackBackground) {
            scheme.copy(
                background = Color.Black,
                surface = Color.Black,
            )
        } else {
            scheme
        }
    }


    // Keep status bar icons readable against the themed background (dark icons on a light surface)
    val view = LocalView.current
    if (!view.isInEditMode) {
        val lightStatusBarIcons = resolvedColorScheme.surface.luminance() > 0.5f
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                lightStatusBarIcons
        }
    }

    MaterialTheme(
        colorScheme = resolvedColorScheme,
        typography = typography,
        content = content
    )
}

@Composable
fun EscapeThemePreview(content: @Composable (() -> Unit)) {
    MaterialTheme(
        colorScheme = darkSchemeEscapeTheme,
        typography = escapeType(GoogleSansFlexRounded),
        content = content
    )
}