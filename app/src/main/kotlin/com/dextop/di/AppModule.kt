package com.dextop.di

import android.content.Context
import com.dextop.data.manager.ExternalDisplayManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing application-level dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideExternalDisplayManager(
        @ApplicationContext context: Context
    ): ExternalDisplayManager {
        return ExternalDisplayManager(context)
    }
}
