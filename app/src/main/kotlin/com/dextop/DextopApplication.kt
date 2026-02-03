package com.dextop

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Dextop.
 * Initializes Hilt dependency injection.
 */
@HiltAndroidApp
class DextopApplication : Application()
