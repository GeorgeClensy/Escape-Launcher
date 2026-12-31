package com.geecee.escapelauncher.core.domain.repository.db

import com.geecee.escapelauncher.core.model.AppUsage
import kotlinx.coroutines.flow.Flow

interface ScreenTimeRepository {
    fun onAppOpened(packageName: String)
    suspend fun onAppClosed(packageName: String): Int
    suspend fun hasActiveSession(): Boolean
    suspend fun getActiveSessionPackageName(): String?
    suspend fun clearOldData()
    suspend fun getTotalUsageForDate(date: String): Long
    suspend fun getUsageForApp(packageName: String, date: String): Long
    suspend fun getScreenTimeListSorted(date: String): List<AppUsage>
    fun getScreenTimeListSortedFlow(date: String): Flow<List<AppUsage>>
    fun getTotalUsageForDateFlow(date: String): Flow<Long>
    val allUsageFlow: Flow<List<AppUsage>>
    fun onForegroundAppChanged(packageName: String)
    suspend fun closeActiveSession(): Int
}