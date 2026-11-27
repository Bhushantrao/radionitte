package com.nitte.radio.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nitte.radio.data.local.dao.BookmarkDao
import com.nitte.radio.data.local.dao.DownloadDao
import com.nitte.radio.data.local.dao.RecentlyPlayedDao
import com.nitte.radio.data.local.dao.SongVoteDao
import com.nitte.radio.data.local.entity.BookmarkEntity
import com.nitte.radio.data.local.entity.DownloadEntity
import com.nitte.radio.data.local.entity.RecentlyPlayedEntity
import com.nitte.radio.data.local.entity.SongVoteEntity

@Database(
    entities = [
        BookmarkEntity::class,
        DownloadEntity::class,
        RecentlyPlayedEntity::class,
        SongVoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun downloadDao(): DownloadDao
    abstract fun recentlyPlayedDao(): RecentlyPlayedDao
    abstract fun songVoteDao(): SongVoteDao
}
