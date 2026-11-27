package com.nitte.radio.di

import android.content.Context
import androidx.room.Room
import com.nitte.radio.data.local.AppDatabase
import com.nitte.radio.data.local.dao.BookmarkDao
import com.nitte.radio.data.local.dao.DownloadDao
import com.nitte.radio.data.local.dao.RecentlyPlayedDao
import com.nitte.radio.data.local.dao.SongVoteDao
import com.nitte.radio.data.repository.FakeRadioRepository
import com.nitte.radio.data.repository.RadioRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindRadioRepository(
        fakeRadioRepository: FakeRadioRepository
    ): RadioRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "nitte_radio.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideBookmarkDao(database: AppDatabase): BookmarkDao = database.bookmarkDao()

    @Provides
    fun provideDownloadDao(database: AppDatabase): DownloadDao = database.downloadDao()

    @Provides
    fun provideRecentlyPlayedDao(database: AppDatabase): RecentlyPlayedDao = database.recentlyPlayedDao()

    @Provides
    fun provideSongVoteDao(database: AppDatabase): SongVoteDao = database.songVoteDao()
}
