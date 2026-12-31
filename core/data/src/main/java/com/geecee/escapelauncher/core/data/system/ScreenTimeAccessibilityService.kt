package com.geecee.escapelauncher.core.data.system

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.geecee.escapelauncher.core.domain.repository.android.AppsRepository
import com.geecee.escapelauncher.core.domain.repository.db.ScreenTimeRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@SuppressLint("AccessibilityPolicy")
@AndroidEntryPoint
class ScreenTimeAccessibilityService : AccessibilityService() {
    @Inject
    lateinit var screenTimeRepository: ScreenTimeRepository

    @Inject
    lateinit var appsRepository: AppsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onServiceConnected() {
        super.onServiceConnected()
        ScreenTimeEventManager.setConnected(true)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        ScreenTimeEventManager.setConnected(false)
        serviceScope.launch { screenTimeRepository.closeActiveSession() }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        ScreenTimeEventManager.setConnected(false)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        if (pkg == packageName) {
            // Returned to Escape Launcher (home or settings)
            serviceScope.launch { screenTimeRepository.closeActiveSession() }
            return
        }

        // Ignore SystemUI (notification shade, volume slider), keyboards, and overlays
        val apps = appsRepository.installedApps.value
        val className = event.className?.toString()
        val resolvedPkg = ScreenTimePackageAliases.resolve(pkg, className) { candidate ->
            apps.any { it.packageName == candidate }
        }
        val isTrackableApp = apps.any { it.packageName == resolvedPkg }
        if (isTrackableApp) {
            screenTimeRepository.onForegroundAppChanged(resolvedPkg)
        }
    }

    override fun onInterrupt() {}
}