package com.geecee.escapelauncher.core.ui.utils

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.geecee.escapelauncher.core.common.PermissionClickAction
import com.geecee.escapelauncher.core.common.PermissionPromptDecider
import com.geecee.escapelauncher.core.common.PermissionPromptKeys
import com.geecee.escapelauncher.core.common.PermissionResultAction
import com.geecee.escapelauncher.core.common.hasLocationPermission
import com.geecee.escapelauncher.core.common.hasNotificationPermission
import com.geecee.escapelauncher.core.common.isPermissionPermanentlyDenied
import com.geecee.escapelauncher.core.common.openAppSettings
import com.geecee.escapelauncher.core.common.openNotificationSettings
import com.geecee.escapelauncher.core.common.setPermissionPermanentlyDenied
import com.geecee.escapelauncher.core.common.shouldShowAnyPermissionRationale

/**
 * Holds the current permission state and click handler for a runtime permission prompt.
 *
 * @property isGranted Whether the permission is currently granted.
 * @property requestOrOpenSettings Shows the system permission dialogue if allowed, or opens the
 * relevant system settings screen once the system denial limit has been hit.
 */
@Stable
class PermissionRequestController(
    val isGranted: Boolean,
    val requestOrOpenSettings: () -> Unit,
)

/**
 * Remembers a [PermissionRequestController] for location permissions (`ACCESS_COARSE_LOCATION` and
 * `ACCESS_FINE_LOCATION`), redirecting to App Settings once the system stops allowing the dialogue.
 */
@Composable
fun rememberLocationPermissionController(): PermissionRequestController {
    val permissions = remember {
        arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    return rememberRuntimePermissionController(
        storageKey = PermissionPromptKeys.LOCATION,
        permissions = permissions,
        checkGranted = { hasLocationPermission() },
        openSettings = { openAppSettings() }
    )
}

/**
 * Remembers a [PermissionRequestController] for `POST_NOTIFICATIONS` (Android 13+),
 * redirecting to App Notification Settings once the system stops allowing the dialogue.
 */
@Composable
fun rememberNotificationPermissionController(): PermissionRequestController {
    val permissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyArray()
        }
    }

    return rememberRuntimePermissionController(
        storageKey = PermissionPromptKeys.NOTIFICATIONS,
        permissions = permissions,
        checkGranted = { hasNotificationPermission() },
        openSettings = { openNotificationSettings() }
    )
}

/**
 * Shared Compose state/launcher wiring used by both Onboarding and Settings screens.
 *
 * Behaviour:
 * 1. Keeps [PermissionRequestController.isGranted] synced whenever the screen resumes (e.g., returning from System Settings).
 * 2. Uses `rememberSaveable` for in-flight request metadata so rotating the screen while the system
 *    permission dialogue is open doesn't lose track of whether we were in the rationale state.
 * 3. Delegates click & result decisions to [PermissionPromptDecider] and persists the "limit hit"
 *    state under [storageKey] so Onboarding and Settings stay in sync.
 */
@Composable
private fun rememberRuntimePermissionController(
    storageKey: String,
    permissions: Array<String>,
    checkGranted: Context.() -> Boolean,
    openSettings: Context.() -> Unit
): PermissionRequestController {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Compose Previews run in inspection mode where SharedPreferences / permission checks aren't backed by a real app.
    val isInspection = LocalInspectionMode.current

    var isGranted by remember {
        mutableStateOf(!isInspection && context.checkGranted())
    }
    // Saved across config changes in case the user rotates the device while the system dialogue is up.
    var rationaleBeforeRequest by rememberSaveable(storageKey) { mutableStateOf(false) }
    var requestStartElapsedMs by rememberSaveable(storageKey) { mutableLongStateOf(0L) }

    // Refresh permission status whenever we return to the screen (for instance, after enabling it in Settings).
    DisposableEffect(lifecycleOwner, isInspection) {
        if (isInspection) {
            return@DisposableEffect onDispose {}
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val grantedNow = context.checkGranted()
                isGranted = grantedNow
                // If the user granted it in Settings (or the OS reset to rationale state), clear the limit flag.
                if (grantedNow || activity.shouldShowAnyPermissionRationale(*permissions)) {
                    context.setPermissionPermanentlyDenied(storageKey, false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Receives the user's choice (or immediate OS rejection) after launching the system permission dialogue.
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.values.any { it } || context.checkGranted()
        isGranted = granted

        // Measure how long the dialogue was open so we can tell if Android auto-rejected without showing UI.
        val elapsedMs = if (requestStartElapsedMs > 0L) {
            SystemClock.elapsedRealtime() - requestStartElapsedMs
        } else {
            Long.MAX_VALUE
        }
        val (action, permanentlyDenied) = PermissionPromptDecider.resolveOnResult(
            granted = granted,
            rationaleBeforeRequest = rationaleBeforeRequest,
            rationaleAfterRequest = activity.shouldShowAnyPermissionRationale(*permissions),
            elapsedMs = elapsedMs
        )
        context.setPermissionPermanentlyDenied(storageKey, permanentlyDenied)
        if (action == PermissionResultAction.OPEN_SETTINGS) {
            context.openSettings()
        }
    }

    return PermissionRequestController(
        isGranted = isGranted,
        requestOrOpenSettings = {
            if (!isGranted && permissions.isNotEmpty() && !isInspection) {
                val shouldShowRationale = activity.shouldShowAnyPermissionRationale(*permissions)
                var permanentlyDenied = context.isPermissionPermanentlyDenied(storageKey)

                // Safety check: if Android says rationale is true, it will definitely show the dialogue again.
                if (shouldShowRationale && permanentlyDenied) {
                    context.setPermissionPermanentlyDenied(storageKey, false)
                    permanentlyDenied = false
                }

                when (
                    PermissionPromptDecider.decideOnClick(
                        isGranted = isGranted,
                        shouldShowRationale = shouldShowRationale,
                        permanentlyDenied = permanentlyDenied
                    )
                ) {
                    PermissionClickAction.OPEN_SETTINGS -> context.openSettings()
                    PermissionClickAction.REQUEST_DIALOG -> {
                        // Snapshot rationale & timestamp right before launching so the callback can compare.
                        rationaleBeforeRequest = shouldShowRationale
                        requestStartElapsedMs = SystemClock.elapsedRealtime()
                        launcher.launch(permissions)
                    }
                }
            }
        }
    )
}
