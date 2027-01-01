package com.geecee.escapelauncher.feature.screentime

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.common.formatScreenTime
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.screentime.AppUsage
import com.geecee.escapelauncher.core.ui.composables.screentime.AppUsages
import com.geecee.escapelauncher.core.ui.composables.screentime.ScreenTime

/**
 * Parent UI for ScreenTimeDashboard
 */
@Composable
fun ScreenTimeDashboard(
    screenTimeViewModel: ScreenTimeViewModel = hiltViewModel(LocalActivity.current as ComponentActivity),
    scrollState: ScrollState = rememberScrollState()
) {
    val todayUsage by screenTimeViewModel.totalUsage.collectAsState()
    val yesterdayUsage by screenTimeViewModel.yesterdayTotalUsage.collectAsState()
    val appUsageUiList by screenTimeViewModel.appUsageUiList.collectAsState()

    // UI for ScreenTime screen
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp, 0.dp)
            .verticalScroll(scrollState)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Spacer(Modifier.height(48.dp))

        ScreenTime(
            time = formatScreenTime(todayUsage), increased = todayUsage > yesterdayUsage
        )

        Spacer(Modifier.height(8.dp))

        AppUsages(Modifier.widthIn(max = 500.dp)) {
            if (appUsageUiList.isNotEmpty()) {
                appUsageUiList.forEach { appUsageUi ->
                    AppUsage(
                        appName = appUsageUi.appName,
                        increased = appUsageUi.usageIncreased,
                        time = if (appUsageUi.totalTime > 60000) formatScreenTime(
                            appUsageUi.totalTime
                        ) else "<1m",
                        isTop = appUsageUi == appUsageUiList.first()
                    )
                }
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 16.dp, horizontal = 32.dp)
                ) {
                    Text(
                        text = stringResource(R.string.no_apps_used),
                        modifier = Modifier.align(Alignment.CenterStart),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
