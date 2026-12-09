package com.geecee.escapelauncher.core.common

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit

private const val PERMISSION_PROMPT_PREFS = "permission_prompt_prefs"
private const val KEY_PREFIX_PERMANENTLY_DENIED = "permanently_denied_"

/**
 * Storage keys used to remember whether a permission has hit Android's permanent denial limit
 * across screens (e.g. Onboarding -> Settings) and app restarts.
 */
object PermissionPromptKeys {
    const val LOCATION = "location"
    const val NOTIFICATIONS = "notifications"
}

/** What to do when the user taps a permission button/card. */
enum class PermissionClickAction {
    /** Launch the standard Android runtime permission dialogue. */
    REQUEST_DIALOG,
    /** System won't show the dialogue any more, so send the user to system Settings. */
    OPEN_SETTINGS
}

/** What to do right after the Android permission launcher returns a result. */
enum class PermissionResultAction {
    /** Stay on the current screen. */
    NONE,
    /** Open system Settings because the system suppressed the dialogue immediately without showing it. */
    OPEN_SETTINGS
}

/**
 * Output from [PermissionPromptDecider.resolveOnResult]:
 * - [action]: whether to stay put or open system Settings
 * - [permanentlyDenied]: updated value to persist for future clicks
 */
data class PermissionResultDecision(
    val action: PermissionResultAction,
    val permanentlyDenied: Boolean,
)

/**
 * Pure decision logic for Android runtime permission prompts.
 *
 * Why this exists:
 * Android's `shouldShowRequestPermissionRationale()` returns `false` in BOTH of these cases:
 *  1. The permission has NEVER been requested yet (first click -> system dialogue WILL appear).
 *  2. The user has hit Android's denial limit / "Don't ask again" (system dialogue will NOT appear).
 *
 * Because those two states look identical from Android's API alone, we track `permanentlyDenied`
 * ourselves and detect the `rationale: true -> false` transition when the user declines the final
 * allowed prompt:
 *  - Click 1 (fresh): rationale is false -> show dialogue #1.
 *  - Decline #1: rationale becomes true -> stay on screen; next click can show dialogue #2.
 *  - Click 2: rationale is true -> show dialogue #2.
 *  - Decline #2: rationale drops true -> false -> mark `permanentlyDenied = true`, stay on screen
 *    (don't yank the user into Settings right when they tapped "Don't allow").
 *  - Click 3+: `permanentlyDenied` is true and rationale is false -> open system Settings.
 */
object PermissionPromptDecider {
    /**
     * If `launch()` returns in under 250ms with no rationale change, Android auto-rejected the
     * request without ever displaying a dialogue (e.g. the user already permanently denied it in
     * an older app version before we started persisting `permanentlyDenied`, or revoked it in Settings).
     */
    const val AUTO_REJECT_THRESHOLD_MS = 250L

    /**
     * Decides what should happen when the user taps the permission button/card.
     */
    fun decideOnClick(
        isGranted: Boolean,
        shouldShowRationale: Boolean,
        permanentlyDenied: Boolean
    ): PermissionClickAction {
        if (isGranted) return PermissionClickAction.REQUEST_DIALOG

        // Only redirect to Settings if we already know we hit the limit AND Android isn't
        // telling us it can show the dialogue again.
        return if (permanentlyDenied && !shouldShowRationale) {
            PermissionClickAction.OPEN_SETTINGS
        } else {
            PermissionClickAction.REQUEST_DIALOG
        }
    }

    /**
     * Decides how to update [PermissionResultDecision.permanentlyDenied] and whether to open
     * Settings after the system permission launcher returns.
     */
    fun resolveOnResult(
        granted: Boolean,
        rationaleBeforeRequest: Boolean,
        rationaleAfterRequest: Boolean,
        elapsedMs: Long
    ): PermissionResultDecision {
        // User granted it (or one-time permission was allowed) -> clear any denied state.
        if (granted) {
            return PermissionResultDecision(
                action = PermissionResultAction.NONE,
                permanentlyDenied = false
            )
        }

        // Android says we can still show a rationale/dialogue again next time -> definitely not at the limit yet.
        if (rationaleAfterRequest) {
            return PermissionResultDecision(
                action = PermissionResultAction.NONE,
                permanentlyDenied = false
            )
        }

        // Rationale was true before this request and is now false:
        // the user just tapped "Don't allow" on the final allowed dialogue and hit the system limit.
        // Mark permanentlyDenied for the NEXT click, but stay on screen right now.
        if (rationaleBeforeRequest) {
            return PermissionResultDecision(
                action = PermissionResultAction.NONE,
                permanentlyDenied = true
            )
        }

        // Both before and after rationale were false. Two possibilities:
        // 1. User saw dialogue #1 and dismissed it (Back / tapped outside) -> elapsedMs >= 250ms ->
        //    Android doesn't count that as a denial, so keep permanentlyDenied = false.
        // 2. System suppressed the dialogue completely (already permanently denied) -> elapsedMs < 250ms ->
        //    mark permanentlyDenied = true and open Settings so the click isn't a dead tap.
        val autoRejectedWithoutDialog = elapsedMs < AUTO_REJECT_THRESHOLD_MS
        return PermissionResultDecision(
            action = if (autoRejectedWithoutDialog) {
                PermissionResultAction.OPEN_SETTINGS
            } else {
                PermissionResultAction.NONE
            },
            permanentlyDenied = autoRejectedWithoutDialog
        )
    }
}

/**
 * Extension function to check if a specific permission is granted
 *
 * @param permission The permission string to check
 * @return True if granted, false otherwise
 */
fun Context.hasPermission(permission: String): Boolean {
    return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}

fun Context.hasLocationPermission(): Boolean {
    return hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) ||
            hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
}

fun Context.hasNotificationPermission(): Boolean {
    return (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) || hasPermission(Manifest.permission.POST_NOTIFICATIONS)
}

/**
 * Returns true if Android indicates any of [permissions] should show a rationale
 * (meaning the user denied once and the system will still allow prompting again).
 */
fun Activity?.shouldShowAnyPermissionRationale(vararg permissions: String): Boolean {
    return this != null && permissions.any {
        ActivityCompat.shouldShowRequestPermissionRationale(this, it)
    }
}

/** Reads whether [key] was previously recorded as having hit Android's denial limit. */
fun Context.isPermissionPermanentlyDenied(key: String): Boolean {
    return getSharedPreferences(PERMISSION_PROMPT_PREFS, Context.MODE_PRIVATE)
        .getBoolean("$KEY_PREFIX_PERMANENTLY_DENIED$key", false)
}

/** Persists whether [key] has hit Android's denial limit. */
fun Context.setPermissionPermanentlyDenied(key: String, permanentlyDenied: Boolean) {
    getSharedPreferences(PERMISSION_PROMPT_PREFS, Context.MODE_PRIVATE)
        .edit {
            putBoolean("$KEY_PREFIX_PERMANENTLY_DENIED$key", permanentlyDenied)
        }
}

fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}

fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}