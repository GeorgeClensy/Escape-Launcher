package com.geecee.escapelauncher.core.domain.securefolder

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.UserManager
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

enum class SecureFolderLaunchResult {
    SUCCESS,
    FAIL
}

/**
 * Launches the Samsung Secure Folder UI as Samsung restricts listing and opening apps from the secure folder from other launchers.
 *
 * @author George Clensy
 */
class LaunchSecureFolderUseCase @Inject constructor() {
    operator fun invoke(
        @ApplicationContext context: Context
    ): SecureFolderLaunchResult {
        // Gets the secure folder profile
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        val userManager = context.getSystemService(UserManager::class.java) ?: return SecureFolderLaunchResult.FAIL
        val profiles = userManager.userProfiles

        val secureFolderProfile = profiles.find { profile ->
            launcherApps.getActivityList(null, profile)
                .any { it.componentName.packageName == "com.samsung.knox.securefolder" }
        }

        // If the user has enabled Secure Folder, launch the UI
        if (secureFolderProfile != null && launcherApps != null) {
            // Find the actual launcher activity from within the profile
            val activityInfo = launcherApps.getActivityList(null, secureFolderProfile)
                .firstOrNull { it.componentName.packageName == "com.samsung.knox.securefolder" }

            if (activityInfo != null) {
                try {
                    launcherApps.startMainActivity(
                        activityInfo.componentName, secureFolderProfile, null, null
                    )
                    return SecureFolderLaunchResult.SUCCESS
                } catch (_: Exception) {
                    //todo: do something here
                }
            }
        }

        // If the user has disabled Secure Folder, redirect to Settings and return a fail
        Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }.also { context.startActivity(it) }
        return SecureFolderLaunchResult.FAIL
    }
}