package com.nitte.radio.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val episodeId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val episodeId: String,
    val localPath: String,
    val fileSizeMb: Double,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_played")
data class RecentlyPlayedEntity(
    @PrimaryKey val id: String,
    val episodeId: String?,
    val title: String,
    val subtitle: String,
    val positionMs: Long,
    val durationMs: Long,
    val isLive: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "song_votes")
data class SongVoteEntity(
    @PrimaryKey val songId: String,
    val votedAt: Long = System.currentTimeMillis()
)
