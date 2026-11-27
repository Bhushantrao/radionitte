package com.nitte.radio.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nitte.radio.data.local.entity.BookmarkEntity
import com.nitte.radio.data.local.entity.DownloadEntity
import com.nitte.radio.data.local.entity.RecentlyPlayedEntity
import com.nitte.radio.data.local.entity.SongVoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE episodeId = :episodeId")
    suspend fun deleteBookmark(episodeId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE episodeId = :episodeId)")
    fun isBookmarked(episodeId: String): Flow<Boolean>
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY downloadedAt DESC")
    fun getAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE episodeId = :episodeId LIMIT 1")
    suspend fun getDownload(episodeId: String): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadEntity)

    @Query("DELETE FROM downloads WHERE episodeId = :episodeId")
    suspend fun deleteDownload(episodeId: String)

    @Query("DELETE FROM downloads")
    suspend fun deleteAllDownloads()

    @Query("SELECT EXISTS(SELECT 1 FROM downloads WHERE episodeId = :episodeId)")
    fun isDownloaded(episodeId: String): Flow<Boolean>

    @Query("SELECT COUNT(*) FROM downloads")
    fun getDownloadCount(): Flow<Int>
}

@Dao
interface RecentlyPlayedDao {
    @Query("SELECT * FROM recently_played ORDER BY timestamp DESC LIMIT 30")
    fun getRecentlyPlayed(): Flow<List<RecentlyPlayedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentlyPlayed(item: RecentlyPlayedEntity)

    @Query("DELETE FROM recently_played")
    suspend fun clearHistory()
}

@Dao
interface SongVoteDao {
    @Query("SELECT * FROM song_votes")
    fun getAllVotes(): Flow<List<SongVoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVote(vote: SongVoteEntity)

    @Query("DELETE FROM song_votes WHERE songId = :songId")
    suspend fun deleteVote(songId: String)

    @Query("SELECT COUNT(*) FROM song_votes")
    fun getVoteCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM song_votes WHERE songId = :songId)")
    fun isVoted(songId: String): Flow<Boolean>
}
