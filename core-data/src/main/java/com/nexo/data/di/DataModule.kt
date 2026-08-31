package com.nexo.data.di

import android.content.Context
import androidx.room.Room
import com.nexo.common.di.DefaultDispatcherProvider
import com.nexo.common.di.DispatcherProvider
import com.nexo.common.network.ConnectionManager
import com.nexo.data.datasource.LocalFileDataSource
import com.nexo.data.datasource.LocalSettingsDataSource
import com.nexo.data.datasource.cloud.BoxDataSource
import com.nexo.data.datasource.cloud.DropboxDataSource
import com.nexo.data.datasource.cloud.FtpDataSource
import com.nexo.data.datasource.cloud.GoogleDriveDataSource
import com.nexo.data.datasource.cloud.OneDriveDataSource
import com.nexo.data.datasource.cloud.SftpDataSource
import com.nexo.data.db.NexoDatabase
import com.nexo.data.repository.CloudRepository
import com.nexo.data.repository.FileRepositoryImpl
import com.nexo.data.repository.FavoriteRepositoryImpl
import com.nexo.data.repository.RecentRepositoryImpl
import com.nexo.data.repository.SettingsRepositoryImpl
import com.nexo.domain.repository.FileRepository
import com.nexo.domain.repository.FavoriteRepository
import com.nexo.domain.repository.RecentRepository
import com.nexo.domain.repository.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NexoDatabase =
        Room.databaseBuilder(
            context,
            NexoDatabase::class.java,
            "nexo_database"
        ).build()

    @Provides
    @Singleton
    fun provideFileDataSource(
        @ApplicationContext context: Context,
        dispatchers: DispatcherProvider
    ): LocalFileDataSource = LocalFileDataSource(context, dispatchers)

    @Provides
    @Singleton
    fun provideFileRepository(
        localDataSource: LocalFileDataSource,
        dispatchers: DispatcherProvider
    ): FileRepository = FileRepositoryImpl(localDataSource, dispatchers)

    @Provides
    @Singleton
    fun provideFavoriteRepository(
        database: NexoDatabase,
        dispatchers: DispatcherProvider
    ): FavoriteRepository = FavoriteRepositoryImpl(database.favoriteDao(), dispatchers)

    @Provides
    @Singleton
    fun provideRecentRepository(
        database: NexoDatabase,
        dispatchers: DispatcherProvider
    ): RecentRepository = RecentRepositoryImpl(database.recentDao(), dispatchers)

    @Provides
    @Singleton
    fun provideSettingsRepository(
        @ApplicationContext context: Context,
        dispatchers: DispatcherProvider
    ): SettingsRepository = SettingsRepositoryImpl(LocalSettingsDataSource(context, dispatchers))

    @Provides
    @Singleton
    fun provideGoogleDriveDataSource(
        dispatchers: DispatcherProvider
    ): GoogleDriveDataSource = GoogleDriveDataSource(dispatchers)

    @Provides
    @Singleton
    fun provideDropboxDataSource(
        dispatchers: DispatcherProvider
    ): DropboxDataSource = DropboxDataSource(dispatchers)

    @Provides
    @Singleton
    fun provideSftpDataSource(
        dispatchers: DispatcherProvider
    ): SftpDataSource = SftpDataSource(dispatchers)

    @Provides
    @Singleton
    fun provideFtpDataSource(
        dispatchers: DispatcherProvider
    ): FtpDataSource = FtpDataSource(dispatchers)

    @Provides
    @Singleton
    fun provideConnectionManager(): ConnectionManager = ConnectionManager()

    @Provides
    @Singleton
    fun provideCloudRepository(
        connectionManager: ConnectionManager,
        googleDriveDataSource: GoogleDriveDataSource,
        dropboxDataSource: DropboxDataSource,
        oneDriveDataSource: OneDriveDataSource,
        boxDataSource: BoxDataSource,
        sftpDataSource: SftpDataSource,
        ftpDataSource: FtpDataSource,
        dispatchers: DispatcherProvider
    ): CloudRepository = CloudRepository(
        connectionManager,
        googleDriveDataSource,
        dropboxDataSource,
        oneDriveDataSource,
        boxDataSource,
        sftpDataSource,
        ftpDataSource,
        dispatchers
    )
}
