package com.geecee.escapelauncher.feature.appslist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.HomeScreenItem

/**
 * Main App List composable - focuses purely on the list of apps
 */
@Composable
fun AppsList(
    modifier: Modifier = Modifier,
    appListItems: List<AppListItem>,
    showScreenTimeApp: Boolean,
    appsListAlignment: Alignment.Horizontal,
    showWallpaper: Boolean,
    scrollState: LazyListState,
    padding: PaddingValues = PaddingValues(),
    showOpenPrivateSpaceButton: Boolean = false,
    onOpenPrivateSpace: () -> Unit = {},
    onAppOpened: (InstalledApp) -> Unit = {},
    onAppLongClick: (InstalledApp) -> Unit = {},
) {
    Box(
        modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // The main column with all the items in
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp),
            horizontalAlignment = appsListAlignment,
            verticalArrangement = Arrangement.Bottom
        ) {
            item {
                val statusBarHeight = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
                Spacer(modifier = Modifier.height(statusBarHeight + 10.dp))
            }

            items(appListItems, key = { item -> item.app.packageName }) { item ->
                HomeScreenItem(
                    appName = item.app.displayName,
                    screenTime = item.formattedTime,
                    onAppClick = { onAppOpened(item.app) },
                    onAppLongClick = { onAppLongClick(item.app) },
                    showScreenTime = showScreenTimeApp,
                    modifier = Modifier,
                    alignment = appsListAlignment,
                    shadow = showWallpaper,
                    color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary,
                    screenTimeColor = if (showWallpaper) MaterialTheme.colorScheme.secondaryFixed else MaterialTheme.colorScheme.primary,
                    screenTimeAlpha = if (showWallpaper) 1f else 0.5f
                )
            }

            if (showOpenPrivateSpaceButton) {
                item(key = "open_private_space") {
                    Surface(
                        onClick = onOpenPrivateSpace,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.open_private_space),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(padding.calculateBottomPadding()))
            }
        }
    }
}
