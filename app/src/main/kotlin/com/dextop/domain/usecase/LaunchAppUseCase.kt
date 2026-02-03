package com.dextop.domain.usecase

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.dextop.domain.model.AppInfo
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.model.WindowContentType
import com.dextop.domain.repository.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Use case for launching applications in desktop windows.
 * Handles intent creation, multi-window configuration, and window setup.
 */
class LaunchAppUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appRepository: AppRepository
) {
    /**
     * Result of an app launch attempt.
     */
    sealed class LaunchResult {
        data class Success(val window: DesktopWindow) : LaunchResult()
        data class Error(val message: String) : LaunchResult()
    }

    /**
     * Launches an app in a new desktop window.
     *
     * @param packageName Package name of the app to launch.
     * @param displayId ID of the display to launch on.
     * @param initialPosition Initial window position.
     * @param initialSize Initial window size.
     * @return LaunchResult indicating success or failure.
     */
    suspend operator fun invoke(
        packageName: String,
        displayId: Int,
        initialPosition: Offset = Offset(100f, 100f),
        initialSize: Size = Size(800f, 600f)
    ): LaunchResult {
        // Get app info to verify it exists and is compatible
        val appInfo = appRepository.getAppInfo(packageName)
            ?: return LaunchResult.Error("App not found: $packageName")

        // Verify launch intent exists (for validation)
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return LaunchResult.Error("Cannot create launch intent for: $packageName")

        // Don't actually launch the activity - it would replace the desktop
        // Instead, just create a window representation
        // The app needs to be launched separately or embedded differently
        android.util.Log.d("Dextop", "Creating window for: $packageName")

        // Create desktop window representation
        val window = DesktopWindow(
            title = appInfo.appName,
            packageName = packageName,
            position = initialPosition,
            size = initialSize,
            isFocused = true,
            contentType = WindowContentType.Activity(
                packageName = packageName,
                className = null
            )
        )

        return LaunchResult.Success(window)
    }

    /**
     * Validates if an app can be launched in desktop mode.
     *
     * @param appInfo App to validate.
     * @return True if app can be launched in desktop mode.
     */
    fun canLaunchInDesktopMode(appInfo: AppInfo): Boolean {
        // Check if app has a launch intent
        val hasLaunchIntent = context.packageManager
            .getLaunchIntentForPackage(appInfo.packageName) != null

        // Prefer apps that explicitly support multi-window
        return hasLaunchIntent && (appInfo.supportsMultiWindow || appInfo.supportsResizeableActivity)
    }
}
