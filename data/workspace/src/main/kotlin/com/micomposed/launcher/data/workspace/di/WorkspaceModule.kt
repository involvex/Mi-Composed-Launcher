package com.micomposed.launcher.data.workspace.di

import android.content.Context
import androidx.room.Room
import com.micomposed.launcher.data.workspace.local.WorkspaceDatabase
import com.micomposed.launcher.data.workspace.local.WorkspaceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WorkspaceModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): WorkspaceDatabase =
        Room
            .databaseBuilder(context, WorkspaceDatabase::class.java, "launcher_workspace.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideDao(db: WorkspaceDatabase): WorkspaceDao = db.workspaceDao()
}
