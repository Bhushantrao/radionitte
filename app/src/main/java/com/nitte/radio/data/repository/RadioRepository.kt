package com.nitte.radio.data.repository

import com.nitte.radio.data.local.entity.RecentlyPlayedEntity
import com.nitte.radio.data.model.ChannelType
import com.nitte.radio.data.model.Episode
import com.nitte.radio.data.model.LiveChannel
import com.nitte.radio.data.model.PlaybackItem
import com.nitte.radio.data.model.Song
import com.nitte.radio.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Interface defining the campus radio data operations.
 * Allows easy replacement with Firebase (Firestore, Storage, Cloud Messaging) in production.
 */
interface RadioRepository {
    // --- Live Radio & RJ Schedule ---
    fun getLiveChannels(): Flow<List<LiveChannel>>
    fun getSelectedLiveChannel(): Flow<LiveChannel>
    suspend fun selectLiveChannel(channelType: ChannelType)
    fun getRJSchedule(): Flow<List<com.nitte.radio.data.model.RJSchedule>>

    // --- Podcasts & Episodes ---
    fun getEpisodes(): Flow<List<Episode>>
    fun getFeaturedEpisode(): Flow<Episode>
    fun getEpisodeById(id: String): Flow<Episode?>
    fun getEpisodesByCategory(category: String): Flow<List<Episode>>

    // --- Bookmarks & Downloads (Library) ---
    suspend fun toggleBookmark(episodeId: String)
    fun isEpisodeBookmarked(episodeId: String): Flow<Boolean>
    fun getSavedEpisodes(): Flow<List<Episode>>
    fun getDownloadedEpisodes(): Flow<List<Episode>>
    suspend fun markEpisodeDownloaded(episodeId: String, localPath: String, fileSizeMb: Double)
    suspend fun deleteDownload(episodeId: String)
    suspend fun clearAllDownloads()

    // --- Recently Played ---
    fun getRecentlyPlayed(): Flow<List<RecentlyPlayedEntity>>
    suspend fun recordRecentlyPlayed(item: PlaybackItem, positionMs: Long)

    // --- Playlist Voting ---
    fun getSongs(): Flow<List<Song>>
    suspend fun toggleVote(songId: String): Result<Boolean>
    fun getUserVoteCount(): Flow<Int>

    // --- Profile & Stats ---
    fun getUserProfile(): Flow<UserProfile>
    suspend fun updateUserProfile(name: String, branch: String)
}
