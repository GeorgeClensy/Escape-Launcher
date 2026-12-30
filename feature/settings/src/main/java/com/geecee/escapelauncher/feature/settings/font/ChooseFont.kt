package com.geecee.escapelauncher.feature.settings.font

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.theme.ThemeViewModel
import com.geecee.escapelauncher.core.theme.type.getFontFamily
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.EscapeHeader
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsButton
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSpacer


/**
 * Font options in settings
 *
 * @param goBack When back button is pressed
 *
 * @see Settings
 */
@Composable
fun ChooseFont(
    themeViewModel: ThemeViewModel = hiltViewModel(),
    goBack: () -> Unit
) {
    val context = LocalContext.current
    val selectedFont by themeViewModel.font.collectAsState(initial = DefaultSettings.FONT)

    val fontNames = listOf(
        "Outfit",
        "Jost",
        "Inter",
        "Lexend",
        "Google Sans Flex",
        "Work Sans",
        "Poppins",
        "Roboto",
        "Open Sans",
        "Lora",
        "IBM Plex Sans",
        "IBM Plex Serif",
        "System"
    )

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
            item { EscapeHeader(goBack = goBack, title = stringResource(R.string.font)) }

            itemsIndexed(fontNames) { index, fontName ->
                SettingsButton(
                    label = fontName,
                    onClick = {
                        themeViewModel.setFont(fontName)
                    },
                    isTopOfGroup = index == 0,
                    isBottomOfGroup = index == fontNames.lastIndex,
                    fontFamily = getFontFamily(context, fontName),
                    isSelected = fontName == selectedFont
                )
            }

            item { SettingsSpacer() }
            item { SettingsSpacer() }
        }
    }
}