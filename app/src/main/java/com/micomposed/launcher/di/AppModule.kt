package com.micomposed.launcher.di

import android.content.Context
import com.micomposed.launcher.core.common.DefaultDispatchersProvider
import com.micomposed.launcher.core.common.DispatchersProvider
import com.micomposed.launcher.core.datastore.LauncherPreferencesStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDispatchers(): DispatchersProvider = DefaultDispatchersProvider()

    @Provides
    @Singleton
    fun providePreferencesStore(
        @ApplicationContext context: Context,
    ): LauncherPreferencesStore = LauncherPreferencesStore(context)
}
