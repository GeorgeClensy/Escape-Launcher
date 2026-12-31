package com.geecee.escapelauncher.core.data.repository.db

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.geecee.escapelauncher.core.common.getLogicalDatesPair
import com.geecee.escapelauncher.core.common.splitUsageByLogicalDay
import com.geecee.escapelauncher.core.data.database.AppUsageDao
import com.geecee.escapelauncher.core.data.datastore.PreferencesKeys
import com.geecee.escapelauncher.core.data.entity.AppUsageEntity
import com.geecee.escapelauncher.core.data.system.ScreenTimeEventManager
import com.geecee.escapelauncher.core.di.ApplicationScope
import com.geecee.escapelauncher.core.domain.repository.db.ScreenTimeRepository
import com.geecee.escapelauncher.core.domain.repository.settings.ScreenTimeSettingsRepository
import com.geecee.escapelauncher.core.model.AppUsage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreenTimeRepositoryImpl @Inject constructor(
    private val appUsageDao: AppUsageDao,
    private val dataStore: DataStore<Preferences>,
    private val screenTimeSettingsRepository: ScreenTimeSettingsRepository,
    @ApplicationScope private val scope: CoroutineScope,
    @ApplicationContext private val context: Context
) : ScreenTimeRepository {
    private val sessionMutex = Mutex()

    init {
        // Register the screen-off receiver globally using application context
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                    scope.launch(Dispatchers.IO) {
                        closeActiveSession()
                    }
                }
            }
        }

        // Safe registration across Android versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
    }

    override val allUsageFlow: Flow<List<AppUsage>> = appUsageDao.getAllUsageFlow().map { entities ->
        entities.map { usage ->
            AppUsage(
                packageName = usage.packageName,
                totalTime = usage.totalTime
            )
        }
    }

    // Legacy launcher-based hook (no-op when enhanced accessibility tracking is active)
    override fun onAppOpened(packageName: String) {
        if (ScreenTimeEventManager.isServiceConnected.value) {
            return
        }
        val now = System.currentTimeMillis()
        scope.launch(Dispatchers.IO) {
            transitionSession(newPackage = packageName, timestampMs = now)
        }
    }

    override suspend fun hasActiveSession(): Boolean {
        return try {
            val prefs = dataStore.data.first()
            prefs[PreferencesKeys.ACTIVE_SESSION_PACKAGE] != null
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun getActiveSessionPackageName(): String? {
        return try {
            val prefs = dataStore.data.first()
            prefs[PreferencesKeys.ACTIVE_SESSION_PACKAGE]
        } catch (_: Exception) {
            null
        }
    }

    // Legacy launcher resume hook (no-op when enhanced accessibility tracking is active)
    override suspend fun onAppClosed(packageName: String): Int {
        if (ScreenTimeEventManager.isServiceConnected.value) {
            return 0
        }
        return transitionSession(newPackage = null, timestampMs = System.currentTimeMillis())
    }

    // Called by ScreenTimeAccessibilityService when the foreground app changes
    override fun onForegroundAppChanged(packageName: String) {
        val now = System.currentTimeMillis()
        scope.launch(Dispatchers.IO) {
            transitionSession(newPackage = packageName, timestampMs = now)
        }
    }

    // Called by ACTION_SCREEN_OFF and when returning to Escape Launcher
    override suspend fun closeActiveSession(): Int {
        return transitionSession(newPackage = null, timestampMs = System.currentTimeMillis())
    }

    private suspend fun transitionSession(newPackage: String?, timestampMs: Long): Int =
        sessionMutex.withLock {
            var oldPackage: String? = null
            var oldStartTime: Long? = null

            try {
                val activePkg = dataStore.data.first()[PreferencesKeys.ACTIVE_SESSION_PACKAGE]
                // Ignore duplicate window-state-changed events from the same foreground app
                if (newPackage != null && newPackage == activePkg) {
                    return@withLock 0
                }

                dataStore.edit { prefs ->
                    oldPackage = prefs[PreferencesKeys.ACTIVE_SESSION_PACKAGE]
                    oldStartTime = prefs[PreferencesKeys.ACTIVE_SESSION_START_TIME]

                    if (newPackage != null) {
                        prefs[PreferencesKeys.ACTIVE_SESSION_PACKAGE] = newPackage
                        prefs[PreferencesKeys.ACTIVE_SESSION_START_TIME] = timestampMs
                    } else {
                        prefs.remove(PreferencesKeys.ACTIVE_SESSION_PACKAGE)
                        prefs.remove(PreferencesKeys.ACTIVE_SESSION_START_TIME)
                    }
                }
            } catch (e: Exception) {
                Log.e("ScreenTimeRepository", "Error updating active session: ${e.message}")
                return@withLock 0
            }

            val startTime = oldStartTime ?: return@withLock 0
            val targetPackage = oldPackage ?: return@withLock 0
            val dayStartHour = screenTimeSettingsRepository.dayStartHour.first()
            val segments = splitUsageByLogicalDay(startTime, timestampMs, dayStartHour)
            if (segments.isEmpty()) return@withLock 0

            return@withLock try {
                segments.forEach { (date, durationMs) ->
                    if (durationMs > 0L) {
                        val existingUsage = appUsageDao.getAppUsage(targetPackage, date)
                        val updatedTime = (existingUsage?.totalTime ?: 0L) + durationMs

                        appUsageDao.insertOrUpdate(
                            AppUsageEntity(
                                packageName = targetPackage,
                                date = date,
                                totalTime = updatedTime
                            )
                        )
                        Log.d("ScreenTimeRepository", "InsertOrUpdate: $targetPackage UpdatedTime: $updatedTime")
                    }
                }
                1
            } catch (e: Exception) {
                Log.e("ScreenTimeRepository", "Error saving app usage: ${e.message}")
                0
            }
        }

    override suspend fun clearOldData() {
        val dayStartHour = screenTimeSettingsRepository.dayStartHour.first()
        val (today, yesterday) = getLogicalDatesPair(dayStartHour)

        try {
            appUsageDao.deleteOldDataExcept(today, yesterday)
        } catch (e: Exception) {
            Log.e("ScreenTimeRepository", "Error clearing old data: ${e.message}")
        }
    }

    override suspend fun getTotalUsageForDate(date: String): Long {
        return appUsageDao.getTotalUsageForDate(date) ?: 0L
    }

    override fun getTotalUsageForDateFlow(date: String): Flow<Long> {
        return appUsageDao.getTotalUsageForDateFlow(date).map { it ?: 0L }
    }

    override suspend fun getUsageForApp(packageName: String, date: String): Long {
        return appUsageDao.getAppUsage(packageName, date)?.totalTime ?: 0L
    }

    override suspend fun getScreenTimeListSorted(date: String): List<AppUsage> {
        val usageList = appUsageDao.getUsageListForDate(date)
        return usageList.map { usage ->
            AppUsage(
                packageName = usage.packageName,
                totalTime = usage.totalTime
            )
        }.sortedByDescending { it.totalTime }
    }

    override fun getScreenTimeListSortedFlow(date: String): Flow<List<AppUsage>> {
        return appUsageDao.getUsageListForDateFlow(date).map { usageList ->
            usageList.map { usage ->
                AppUsage(
                    packageName = usage.packageName,
                    totalTime = usage.totalTime
                )
            }.sortedByDescending { it.totalTime }
        }
    }
}