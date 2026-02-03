package com.dextop.di

import com.dextop.data.repository.AppRepositoryImpl
import com.dextop.data.repository.DesktopStateRepositoryImpl
import com.dextop.data.repository.DisplayRepositoryImpl
import com.dextop.domain.repository.AppRepository
import com.dextop.domain.repository.DesktopStateRepository
import com.dextop.domain.repository.DisplayRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing repository implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDisplayRepository(
        impl: DisplayRepositoryImpl
    ): DisplayRepository

    @Binds
    @Singleton
    abstract fun bindAppRepository(
        impl: AppRepositoryImpl
    ): AppRepository

    @Binds
    @Singleton
    abstract fun bindDesktopStateRepository(
        impl: DesktopStateRepositoryImpl
    ): DesktopStateRepository
}
