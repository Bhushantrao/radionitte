package com.nitte.radio.data.repository

import com.nitte.radio.Config
import com.nitte.radio.data.local.AppDatabase
import com.nitte.radio.data.local.entity.BookmarkEntity
import com.nitte.radio.data.local.entity.DownloadEntity
import com.nitte.radio.data.local.entity.RecentlyPlayedEntity
import com.nitte.radio.data.local.entity.SongVoteEntity
import com.nitte.radio.data.model.ChannelType
import com.nitte.radio.data.model.Episode
import com.nitte.radio.data.model.LiveChannel
import com.nitte.radio.data.model.PlaybackItem
import com.nitte.radio.data.model.Song
import com.nitte.radio.data.model.UserProfile
import com.nitte.radio.data.preferences.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeRadioRepository @Inject constructor(
    private val database: AppDatabase,
    private val settingsDataStore: SettingsDataStore
) : RadioRepository {

    private val bookmarkDao = database.bookmarkDao()
    private val downloadDao = database.downloadDao()
    private val recentlyPlayedDao = database.recentlyPlayedDao()
    private val songVoteDao = database.songVoteDao()

    private val liveChannels = listOf(
        LiveChannel(
            type = ChannelType.MAIN,
            name = "Main",
            showName = "Campus Beats",
            rjName = "RJ Akash",
            timingText = "8–9 am",
            listenerCount = 124,
            streamUrl = Config.LIVE_STREAM_MAIN,
            rawResName = Config.SAMPLE_RADIO_RAW
        ),
        LiveChannel(
            type = ChannelType.EVENTS,
            name = "Events",
            showName = "Fest Vibes Live",
            rjName = "RJ Shreya",
            timingText = "12–2 pm",
            listenerCount = 87,
            streamUrl = Config.LIVE_STREAM_EVENTS,
            rawResName = Config.SAMPLE_RADIO_RAW
        ),
        LiveChannel(
            type = ChannelType.MUSIC,
            name = "Music",
            showName = "Non-stop Hits",
            rjName = "RJ Varun",
            timingText = "All day",
            listenerCount = 156,
            streamUrl = Config.LIVE_STREAM_MUSIC,
            rawResName = Config.SAMPLE_RADIO_RAW
        )
    )

    private val selectedChannelTypeFlow = MutableStateFlow(ChannelType.MAIN)

    private val initialEpisodes = listOf(
        Episode(
            id = "ep_beyond_classroom",
            title = "Beyond the classroom",
            showName = "Campus Stories",
            host = "Student Council",
            durationText = "18 min",
            durationMs = 18 * 60 * 1000L,
            description = "Ananya and her roommates talk about late-night Maggi runs, mess menu debates and surviving the first hostel exam season.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            rawResName = Config.SAMPLE_PODCAST_RAW,
            imageUrl = "https://picsum.photos/seed/nitte1/400/400",
            category = "Campus Stories",
            dateText = "2 days ago",
            fileSizeMb = 18.0
        ),
        Episode(
            id = "ep_hostel_diaries",
            title = "Hostel Diaries · Ep 4",
            showName = "Campus Stories",
            host = "Ananya",
            durationText = "12 min",
            durationMs = 12 * 60 * 1000L,
            description = "Hostel life uncensored: surviving room inspections, midnight canteen trips, and turning roommates into lifelong family.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            rawResName = Config.SAMPLE_PODCAST_RAW,
            imageUrl = "https://picsum.photos/seed/nitte2/400/400",
            category = "Fests",
            dateText = "Nov 18",
            fileSizeMb = 12.0
        ),
        Episode(
            id = "ep_tech_talks",
            title = "Tech Talks",
            showName = "Tech Talks",
            host = "MCA Club",
            durationText = "24 min",
            durationMs = 24 * 60 * 1000L,
            description = "Exploring open source, building AI agents on campus, and preparing for the upcoming NMAMIT annual hackathon.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            rawResName = Config.SAMPLE_PODCAST_RAW,
            imageUrl = "https://picsum.photos/seed/nitte3/400/400",
            category = "Tech",
            dateText = "Nov 16",
            fileSizeMb = 24.0
        ),
        Episode(
            id = "ep_nitte_edit",
            title = "The Nitte Edit",
            showName = "The Nitte Edit",
            host = "Student RJ",
            durationText = "16 min",
            durationMs = 16 * 60 * 1000L,
            description = "Insider placement stories, off-campus interview preparation hacks, and placement cell guidelines.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            rawResName = Config.SAMPLE_PODCAST_RAW,
            imageUrl = "https://picsum.photos/seed/nitte4/400/400",
            category = "Placements",
            dateText = "Nov 14",
            fileSizeMb = 16.0
        ),
        Episode(
            id = "ep_campus_beats_rewind",
            title = "Campus Beats Rewind",
            showName = "Campus Beats",
            host = "RJ Akash",
            durationText = "30 min",
            durationMs = 30 * 60 * 1000L,
            description = "The best student call-ins, campus gossips, song dedications and morning shoutouts from NMAMIT radio.",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            rawResName = Config.SAMPLE_PODCAST_RAW,
            imageUrl = "https://picsum.photos/seed/nitte5/400/400",
            category = "Fests",
            dateText = "Nov 12",
            fileSizeMb = 30.0
        )
    )

    private val baseSongs = listOf(
        Song(id = "song_1", title = "Golden Hour", artist = "JVKE", voteCount = 129),
        Song(id = "song_2", title = "Until I Found You", artist = "Stephen Sanchez", voteCount = 96),
        Song(id = "song_3", title = "Night Changes", artist = "One Direction", voteCount = 84),
        Song(id = "song_4", title = "Perfect", artist = "Ed Sheeran", voteCount = 72)
    )

    init {
        // Pre-seed default states if needed
        CoroutineScope(Dispatchers.IO).launch {
            if (songVoteDao.getVoteCount().first() == 0) {
                // Seed 1 vote for Golden Hour to match Figma ("1 of 3 votes used")
                songVoteDao.insertVote(SongVoteEntity("song_1"))
            }
            if (bookmarkDao.getAllBookmarks().first().isEmpty()) {
                // Pre-seed some bookmarks to match Figma initial numbers
                bookmarkDao.insertBookmark(BookmarkEntity("ep_hostel_diaries"))
            }
            if (downloadDao.getDownloadCount().first() == 0) {
                // Pre-seed downloads to match Figma (Hostel Diaries, Campus Stories, Tech Talks)
                downloadDao.insertDownload(DownloadEntity("ep_beyond_classroom", "offline_beyond.mp3", 18.0))
                downloadDao.insertDownload(DownloadEntity("ep_hostel_diaries", "offline_hostel.mp3", 12.0))
                downloadDao.insertDownload(DownloadEntity("ep_tech_talks", "offline_tech.mp3", 24.0))
            }
        }
    }

    private val rjSchedules = listOf(
        com.nitte.radio.data.model.RJSchedule(
            id = "rj_akash",
            rjName = "RJ Akash",
            showName = "Campus Beats",
            timingText = "8:00 – 9:00 AM",
            daysText = "Weekdays (Mon–Fri)",
            description = "Morning campus beats, college announcements, weather updates, and student shoutouts.",
            isCurrentlyLive = true,
            channelType = ChannelType.MAIN
        ),
        com.nitte.radio.data.model.RJSchedule(
            id = "rj_shreya",
            rjName = "RJ Shreya",
            showName = "Fest Vibes Live",
            timingText = "12:00 – 2:00 PM",
            daysText = "Mon, Wed, Fri",
            description = "Campus festival announcements, Incridea highlights, club events, and live song requests.",
            isCurrentlyLive = false,
            channelType = ChannelType.EVENTS
        ),
        com.nitte.radio.data.model.RJSchedule(
            id = "rj_varun",
            rjName = "RJ Varun",
            showName = "NMAMIT Sunset Jam",
            timingText = "5:00 – 7:00 PM",
            daysText = "Daily",
            description = "Acoustic covers, indie tracks, and evening campus unwinding after lectures.",
            isCurrentlyLive = false,
            channelType = ChannelType.MUSIC
        ),
        com.nitte.radio.data.model.RJSchedule(
            id = "rj_ananya",
            rjName = "RJ Ananya",
            showName = "Hostel Night Owl",
            timingText = "9:00 – 11:00 PM",
            daysText = "Sat & Sun",
            description = "Late-night student confessions, hostel exam stories, and midnight chill tunes.",
            isCurrentlyLive = false,
            channelType = ChannelType.MAIN
        )
    )

    override fun getRJSchedule(): Flow<List<com.nitte.radio.data.model.RJSchedule>> = MutableStateFlow(rjSchedules)

    override fun getLiveChannels(): Flow<List<LiveChannel>> = MutableStateFlow(liveChannels)

    override fun getSelectedLiveChannel(): Flow<LiveChannel> {
        return selectedChannelTypeFlow.map { type ->
            liveChannels.firstOrNull { it.type == type } ?: liveChannels.first()
        }
    }

    override suspend fun selectLiveChannel(channelType: ChannelType) {
        selectedChannelTypeFlow.value = channelType
    }

    override fun getEpisodes(): Flow<List<Episode>> {
        return combine(
            bookmarkDao.getAllBookmarks(),
            downloadDao.getAllDownloads()
        ) { bookmarks, downloads ->
            val bookmarkedIds = bookmarks.map { it.episodeId }.toSet()
            val downloadMap = downloads.associateBy { it.episodeId }

            initialEpisodes.map { ep ->
                val dl = downloadMap[ep.id]
                ep.copy(
                    isSaved = bookmarkedIds.contains(ep.id),
                    isDownloaded = dl != null,
                    localFilePath = dl?.localPath
                )
            }
        }
    }

    override fun getFeaturedEpisode(): Flow<Episode> {
        return getEpisodes().map { list ->
            list.firstOrNull { it.id == "ep_beyond_classroom" } ?: list.first()
        }
    }

    override fun getEpisodeById(id: String): Flow<Episode?> {
        return getEpisodes().map { list -> list.firstOrNull { it.id == id } }
    }

    override fun getEpisodesByCategory(category: String): Flow<List<Episode>> {
        return getEpisodes().map { list ->
            if (category == "All") list
            else list.filter { it.category.equals(category, ignoreCase = true) }
        }
    }

    override suspend fun toggleBookmark(episodeId: String) {
        val bookmarks = bookmarkDao.getAllBookmarks().first()
        if (bookmarks.any { it.episodeId == episodeId }) {
            bookmarkDao.deleteBookmark(episodeId)
        } else {
            bookmarkDao.insertBookmark(BookmarkEntity(episodeId))
        }
    }

    override fun isEpisodeBookmarked(episodeId: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(episodeId)
    }

    override fun getSavedEpisodes(): Flow<List<Episode>> {
        return getEpisodes().map { list -> list.filter { it.isSaved } }
    }

    override fun getDownloadedEpisodes(): Flow<List<Episode>> {
        return getEpisodes().map { list -> list.filter { it.isDownloaded } }
    }

    override suspend fun markEpisodeDownloaded(episodeId: String, localPath: String, fileSizeMb: Double) {
        downloadDao.insertDownload(DownloadEntity(episodeId, localPath, fileSizeMb))
    }

    override suspend fun deleteDownload(episodeId: String) {
        downloadDao.deleteDownload(episodeId)
    }

    override suspend fun clearAllDownloads() {
        downloadDao.deleteAllDownloads()
    }

    override fun getRecentlyPlayed(): Flow<List<RecentlyPlayedEntity>> {
        return recentlyPlayedDao.getRecentlyPlayed()
    }

    override suspend fun recordRecentlyPlayed(item: PlaybackItem, positionMs: Long) {
        recentlyPlayedDao.insertRecentlyPlayed(
            RecentlyPlayedEntity(
                id = "${item.id}_${System.currentTimeMillis()}",
                episodeId = item.episodeId,
                title = item.title,
                subtitle = item.subtitle,
                positionMs = positionMs,
                durationMs = item.durationMs,
                isLive = item.isLive
            )
        )
    }

    override fun getSongs(): Flow<List<Song>> {
        return songVoteDao.getAllVotes().map { userVotes ->
            val votedIds = userVotes.map { it.songId }.toSet()
            baseSongs.map { song ->
                val isVoted = votedIds.contains(song.id)
                song.copy(
                    isVoted = isVoted,
                    voteCount = song.voteCount + if (isVoted && song.id != "song_1") 1 else 0
                )
            }
        }
    }

    override suspend fun toggleVote(songId: String): Result<Boolean> {
        val currentVotes = songVoteDao.getAllVotes().first()
        val alreadyVoted = currentVotes.any { it.songId == songId }
        return if (alreadyVoted) {
            songVoteDao.deleteVote(songId)
            Result.success(false)
        } else {
            if (currentVotes.size >= Config.MAX_VOTES_PER_USER) {
                Result.failure(IllegalStateException("Maximum of ${Config.MAX_VOTES_PER_USER} votes allowed. Deselect another song to change your vote."))
            } else {
                songVoteDao.insertVote(SongVoteEntity(songId))
                Result.success(true)
            }
        }
    }

    override fun getUserVoteCount(): Flow<Int> = songVoteDao.getVoteCount()

    override fun getUserProfile(): Flow<UserProfile> {
        return combine(
            settingsDataStore.userNameFlow,
            settingsDataStore.userBranchFlow,
            songVoteDao.getVoteCount(),
            bookmarkDao.getAllBookmarks(),
            downloadDao.getDownloadCount()
        ) { name, branch, votes, bookmarks, downloads ->
            UserProfile(
                name = name,
                title = branch,
                avatarInitial = if (name.isNotEmpty()) name.first().uppercase() else "R",
                votesCast = 17 + votes, // Base campus total + active session votes
                savedCount = bookmarks.size,
                downloadCount = downloads
            )
        }
    }

    override suspend fun updateUserProfile(name: String, branch: String) {
        settingsDataStore.updateUserProfile(name, branch)
    }
}
