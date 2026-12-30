package com.geecee.escapelauncher.feature.screentime

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.common.formatScreenTime
import com.geecee.escapelauncher.core.theme.colours.escapeGreen
import com.geecee.escapelauncher.core.theme.colours.escapeRed
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.screentime.AppUsage
import com.geecee.escapelauncher.core.ui.composables.screentime.AppUsages
import com.geecee.escapelauncher.core.ui.composables.screentime.ScreenTime
import com.geecee.escapelauncher.core.ui.composables.screentime.ScreenTimeInfoBox
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSpacer

/**
 * Parent UI for ScreenTimeDashboard
 */
@Composable
fun ScreenTimeDashboard(
    screenTimeViewModel: ScreenTimeViewModel = hiltViewModel(LocalActivity.current as ComponentActivity)
) {
    val todayUsage by screenTimeViewModel.totalUsage.collectAsState()
    val yesterdayUsage by screenTimeViewModel.yesterdayTotalUsage.collectAsState()
    val appUsageUiList by screenTimeViewModel.appUsageUiList.collectAsState()

    // UI for ScreenTime screen
    Column(
        Modifier
            .fillMaxSize()
            .padding(15.dp, 0.dp)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        Spacer(Modifier.height(120.dp))

        ScreenTime(
            time = formatScreenTime(todayUsage),
            increased = todayUsage > yesterdayUsage
        )

        Spacer(Modifier.height(15.dp))

        Row(
            Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            val totalDayHours = 16
            val totalMs = totalDayHours * 60L * 60 * 1000

            val percentOfYourDayOnYourPhone = ((todayUsage.toDouble() / totalMs) * 100).toInt()
            ScreenTimeInfoBox(
                text = stringResource(R.string.of_your_day_spent_on_your_phone),
                percent = ((todayUsage.toDouble() / totalMs) * 100).toInt(),
                percentageColour = if (percentOfYourDayOnYourPhone < 10) escapeGreen else escapeRed,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
            )

            val percentHigherThanRec = screenTimeViewModel.calculateOveragePercentageUseCase(todayUsage)
            ScreenTimeInfoBox(
                text = stringResource(R.string.higher_we_rec),
                percent = percentHigherThanRec,
                percentageColour = if (percentHigherThanRec < 1) escapeGreen else escapeRed,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
            )
        }

        Spacer(Modifier.height(15.dp))

        AppUsages(Modifier.widthIn(max = 500.dp)) {
            if (appUsageUiList.isNotEmpty()) {
                appUsageUiList.forEach { appUsageUi ->
                    AppUsage(
                        appName = appUsageUi.appName,
                        increased = appUsageUi.usageIncreased,
                        time = if (appUsageUi.totalTime > 60000) formatScreenTime(
                            appUsageUi.totalTime
                        ) else "<1m"
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.no_apps_used),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        SettingsSpacer()
        SettingsSpacer()

    }
}
