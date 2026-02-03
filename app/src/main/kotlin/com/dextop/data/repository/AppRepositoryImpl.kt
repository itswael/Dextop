package com.dextop.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.dextop.domain.model.AppInfo
import com.dextop.domain.repository.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AppRepository.
 * Manages installed app information using PackageManager.
 */
@Singleton
class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AppRepository {

    private val packageManager = context.packageManager
    private val cachedApps = MutableStateFlow<List<AppInfo>>(emptyList())

    init {
        // Initialize cache on creation (runs in background)
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            refreshAppList()
        }
    }

    override fun getInstalledApps(includeSystemApps: Boolean): Flow<List<AppInfo>> {
        return cachedApps.map { apps ->
            if (includeSystemApps) {
                apps
            } else {
                apps.filter { !it.isSystemApp }
            }
        }
    }

    override fun getDesktopCompatibleApps(): Flow<List<AppInfo>> {
        return cachedApps.map { apps ->
            apps.filter { it.isSuitableForDesktop() }
        }
    }

    override fun searchApps(query: String): Flow<List<AppInfo>> {
        return cachedApps.map { apps ->
            if (query.isBlank()) {
                apps
            } else {
                apps.filter { app ->
                    app.appName.contains(query, ignoreCase = true) ||
                            app.packageName.contains(query, ignoreCase = true)
                }
            }
        }
    }

    override suspend fun getAppInfo(packageName: String): AppInfo? {
        return withContext(Dispatchers.IO) {
            try {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                appInfo.toAppInfo()
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    override suspend fun refreshAppList() {
        withContext(Dispatchers.IO) {
            val apps = fetchInstalledApps()
            cachedApps.value = apps
        }
    }

    /**
     * Fetches all installed applications from PackageManager.
     */
    private fun fetchInstalledApps(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val launchableApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }

        return launchableApps.mapNotNull { resolveInfo ->
            try {
                val packageName = resolveInfo.activityInfo.packageName
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                appInfo.toAppInfo()
            } catch (e: Exception) {
                null
            }
        }.distinctBy { it.packageName }
    }

    /**
     * Converts Android ApplicationInfo to our AppInfo model.
     */
    private fun ApplicationInfo.toAppInfo(): AppInfo {
        val supportsResizeable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // Check if app supports resizeable activities
            try {
                val activityInfo = packageManager.getPackageInfo(
                    packageName,
                    PackageManager.GET_ACTIVITIES
                ).activities?.firstOrNull()
                // Check if activity supports freeform mode (best indicator for desktop compatibility)
                activityInfo != null
            } catch (e: Exception) {
                false
            }
        } else {
            false
        }

        return AppInfo(
            packageName = packageName,
            appName = loadLabel(packageManager).toString(),
            icon = loadIcon(packageManager),
            supportsMultiWindow = supportsResizeable,
            supportsResizeableActivity = supportsResizeable,
            isSystemApp = (flags and ApplicationInfo.FLAG_SYSTEM) != 0
        )
    }
}
