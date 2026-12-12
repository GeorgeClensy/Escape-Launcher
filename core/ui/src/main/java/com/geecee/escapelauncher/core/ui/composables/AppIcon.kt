package com.geecee.escapelauncher.core.ui.composables

import android.content.pm.LauncherApps
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.core.graphics.drawable.toBitmap
import com.geecee.escapelauncher.core.model.InstalledApp

@Composable
fun AppIcon(
    app: InstalledApp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val densityDpi = LocalResources.current.displayMetrics.densityDpi

    val iconBitmap = remember(app.componentName, app.packageName, app.user, densityDpi) {
        if (isPreview) return@remember null
        runCatching {
            val launcherApps = context.getSystemService(LauncherApps::class.java)
            val activityInfo = launcherApps
                .getActivityList(app.packageName, app.user)
                .firstOrNull { it.componentName == app.componentName }

            val drawable = if (activityInfo != null) {
                activityInfo.getBadgedIcon(densityDpi)
            } else {
                val appInfo = launcherApps.getApplicationInfo(app.packageName, 0, app.user)
                val unbadged = appInfo.loadUnbadgedIcon(context.packageManager)
                context.packageManager.getUserBadgedIcon(unbadged, app.user)
            }

            drawable.toBitmap().asImageBitmap()
        }.getOrNull()
    }

    if (iconBitmap != null) {
        Image(
            bitmap = iconBitmap,
            contentDescription = app.displayName,
            modifier = modifier
        )
    } else {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = app.displayName,
            tint = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
    }
}
