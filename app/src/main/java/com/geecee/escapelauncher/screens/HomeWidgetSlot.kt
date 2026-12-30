package com.geecee.escapelauncher.screens

import android.appwidget.AppWidgetManager
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.ui.DefaultSettingsUi
import com.geecee.escapelauncher.feature.newwidgets.WidgetRenderer
import com.geecee.escapelauncher.feature.newwidgets.computeWidgetOffsetDp

@Composable
fun HomeWidgetSlot(
    viewModel: HomeWidgetViewModel = hiltViewModel()
) {
    val homeAlignment by viewModel.homeAlignment.collectAsState(initial = DefaultSettingsUi.HOME_ALIGNMENT)
    val widgetOffsetPref by viewModel.widgetOffset.collectAsState(initial = DefaultSettings.WIDGET_OFFSET)
    val widgetId by viewModel.widgetId.collectAsState(initial = DefaultSettings.WIDGET_ID)
    val widgetWidth by viewModel.widgetWidth.collectAsState(initial = DefaultSettings.WIDGET_WIDTH)
    val widgetHeight by viewModel.widgetHeight.collectAsState(initial = DefaultSettings.WIDGET_HEIGHT)
    val widgetHostManager = viewModel.widgetHostManager

    val widgetOffset = remember(homeAlignment, widgetOffsetPref) {
        computeWidgetOffsetDp(widgetOffsetPref)
    }

    if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
        Spacer(Modifier.height(10.dp))
    }

    WidgetRenderer(
        appWidgetId = widgetId,
        widgetHostManager = widgetHostManager,
        modifier = Modifier
            .offset {
                IntOffset(
                    (widgetOffset.dp).toPx().toInt(), 0
                )
            }
            .size(
                widgetWidth.dp, widgetHeight.dp
            )
            .padding(0.dp, 0.dp)
    )
}
