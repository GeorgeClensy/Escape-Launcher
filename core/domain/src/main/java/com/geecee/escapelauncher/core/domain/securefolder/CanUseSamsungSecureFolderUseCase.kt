package com.geecee.escapelauncher.core.domain.securefolder
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SECURE_FOLDER_PACKAGE = "com.samsung.knox.securefolder"

/**
 * Checks if the device has `com.samsung.knox.securefolder` installed with `context.packageManager.getPackageInfo()`
 * Requires Android Pie (API 29) or higher as secure folder was added in Android Pie.
 *
 * @return true if the device has secure folder installed
 * @author George Clensy
 */
class CanUseSamsungSecureFolderUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke(): Boolean = withContext(Dispatchers.IO) {
        if (!Build.MANUFACTURER.equals("samsung", ignoreCase = true)) {
            return@withContext false
        }

        try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    SECURE_FOLDER_PACKAGE,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(SECURE_FOLDER_PACKAGE, 0)
            }

            packageInfo.applicationInfo?.enabled == true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
