package com.nitte.radio.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.nitte.radio.Config
import com.nitte.radio.data.model.ChannelType
import com.nitte.radio.data.model.Episode
import com.nitte.radio.data.model.LiveChannel
import com.nitte.radio.data.model.PlaybackItem
import com.nitte.radio.data.model.StreamQuality
import com.nitte.radio.data.preferences.SettingsDataStore
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.service.RadioMediaSessionService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: RadioRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val TAG = "PlayerViewModel"

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var mediaControllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private var progressTickerJob: Job? = null
    private var sleepTimerJob: Job? = null

    init {
        initMediaController()
        loadInitialState()
    }

    private fun loadInitialState() {
        viewModelScope.launch {
            val quality = settingsDataStore.streamQualityFlow.first()
            _playbackState.update { it.copy(streamQuality = quality) }

            // Default initial live radio channel to display in mini-player (ready to play)
            val initialChannel = repository.getSelectedLiveChannel().first()
            val initialItem = PlaybackItem(
                id = "live_${initialChannel.type.name}",
                title = initialChannel.showName,
                subtitle = "${initialChannel.rjName}  •  NMAMIT Radio",
                mediaUri = initialChannel.streamUrl,
                isLive = true,
                sourceCategory = "Live radio",
                rawResName = initialChannel.rawResName,
                channelType = initialChannel.type
            )
            _playbackState.update {
                it.copy(
                    currentItem = initialItem,
                    isLive = true
                )
            }
        }
    }

    private fun initMediaController() {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, RadioMediaSessionService::class.java)
        )
        mediaControllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        mediaControllerFuture?.addListener({
            try {
                mediaController = mediaControllerFuture?.get()
                setupPlayerListener()
            } catch (e: Exception) {
                Log.e(TAG, "Error connecting to MediaSessionService", e)
            }
        }, { it.run() })
    }

    private fun setupPlayerListener() {
        val controller = mediaController ?: return
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) {
                    startProgressTicker()
                } else {
                    stopProgressTicker()
                    saveCurrentPosition()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        _playbackState.update { it.copy(isBuffering = true) }
                    }
                    Player.STATE_READY -> {
                        _playbackState.update {
                            it.copy(
                                isBuffering = false,
                                durationMs = controller.duration.coerceAtLeast(0L),
                                bufferedPositionMs = controller.bufferedPosition.coerceAtLeast(0L)
                            )
                        }
                    }
                    Player.STATE_ENDED -> {
                        _playbackState.update { it.copy(isPlaying = false, isBuffering = false) }
                        playNextInQueue()
                    }
                    Player.STATE_IDLE -> {
                        _playbackState.update { it.copy(isBuffering = false) }
                    }
                }
            }
        })
    }

    fun playItem(item: PlaybackItem) {
        val controller = mediaController ?: return

        _playbackState.update {
            it.copy(
                currentItem = item,
                isLive = item.isLive,
                isMiniPlayerDismissed = false,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            // Determine effective playback URI
            // 1. If episode is downloaded locally, prioritize local file!
            var playUri = item.mediaUri
            if (!item.isLive && item.episodeId != null) {
                val ep = repository.getEpisodeById(item.episodeId).first()
                if (ep != null && ep.isDownloaded && ep.localFilePath != null && File(ep.localFilePath).exists()) {
                    playUri = Uri.fromFile(File(ep.localFilePath)).toString()
                    Log.d(TAG, "Playing downloaded offline episode: $playUri")
                }
            }

            // Fallback to raw resource if URI is empty
            if (playUri.isBlank() && item.rawResName != null) {
                playUri = "${Config.RAW_RESOURCE_SCHEME}${item.rawResName}"
            }

            val mediaItem = MediaItem.Builder()
                .setUri(playUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(item.title)
                        .setArtist(item.subtitle)
                        .setDisplayTitle(item.title)
                        .build()
                )
                .build()

            controller.setMediaItem(mediaItem)

            // Restore resume position for podcasts
            if (!item.isLive && item.episodeId != null) {
                val resumePos = settingsDataStore.getResumePosition(item.episodeId).first()
                if (resumePos > 0) {
                    controller.seekTo(resumePos)
                }
            }

            controller.prepare()
            controller.play()

            // Record to recently played in Room database
            repository.recordRecentlyPlayed(item, controller.currentPosition)
        }
    }

    fun playLiveChannel(channel: LiveChannel) {
        val item = PlaybackItem(
            id = "live_${channel.type.name}",
            title = channel.showName,
            subtitle = "${channel.rjName}  •  NMAMIT Radio",
            mediaUri = channel.streamUrl,
            isLive = true,
            sourceCategory = "Live radio",
            rawResName = channel.rawResName,
            channelType = channel.type
        )
        viewModelScope.launch {
            repository.selectLiveChannel(channel.type)
        }
        playItem(item)
    }

    fun playEpisode(episode: Episode) {
        val item = PlaybackItem(
            id = episode.id,
            title = episode.title,
            subtitle = "with ${episode.host}  ·  ${episode.showName}",
            mediaUri = episode.audioUrl,
            isLive = false,
            durationMs = episode.durationMs,
            sourceCategory = "Student podcasts",
            imageUrl = episode.imageUrl,
            rawResName = episode.rawResName,
            episodeId = episode.id
        )
        playItem(item)
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_IDLE && _playbackState.value.currentItem != null) {
                playItem(_playbackState.value.currentItem!!)
            } else {
                controller.play()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        controller.seekTo(positionMs)
        _playbackState.update { it.copy(currentPositionMs = positionMs) }
    }

    fun skipForward15() {
        val controller = mediaController ?: return
        val newPos = controller.currentPosition + Config.SEEK_INCREMENT_MS
        controller.seekTo(newPos)
        _playbackState.update { it.copy(currentPositionMs = newPos) }
    }

    fun skipBackward15() {
        val controller = mediaController ?: return
        val newPos = maxOf(0L, controller.currentPosition - Config.SEEK_INCREMENT_MS)
        controller.seekTo(newPos)
        _playbackState.update { it.copy(currentPositionMs = newPos) }
    }

    fun dismissMiniPlayer() {
        mediaController?.stop()
        _playbackState.update {
            it.copy(
                isPlaying = false,
                isMiniPlayerDismissed = true
            )
        }
    }

    fun showFullPlayer() {
        _playbackState.update { it.copy(isFullPlayerOpen = true) }
    }

    fun hideFullPlayer() {
        _playbackState.update { it.copy(isFullPlayerOpen = false) }
    }

    fun setStreamQuality(quality: StreamQuality) {
        viewModelScope.launch {
            settingsDataStore.setStreamQuality(quality)
            _playbackState.update { it.copy(streamQuality = quality) }
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        _playbackState.update { it.copy(sleepTimerMinutesRemaining = minutes) }

        sleepTimerJob = viewModelScope.launch {
            var remaining = minutes
            while (remaining > 0) {
                delay(60000L) // 1 minute
                remaining--
                _playbackState.update { it.copy(sleepTimerMinutesRemaining = remaining) }
            }
            // Timer expired: stop playback
            mediaController?.pause()
            _playbackState.update { it.copy(isPlaying = false, sleepTimerMinutesRemaining = null) }
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _playbackState.update { it.copy(sleepTimerMinutesRemaining = null) }
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = viewModelScope.launch {
            while (true) {
                val controller = mediaController
                if (controller != null && controller.isPlaying) {
                    _playbackState.update {
                        it.copy(
                            currentPositionMs = controller.currentPosition.coerceAtLeast(0L),
                            durationMs = controller.duration.coerceAtLeast(0L),
                            bufferedPositionMs = controller.bufferedPosition.coerceAtLeast(0L)
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressTickerJob?.cancel()
    }

    private fun saveCurrentPosition() {
        val item = _playbackState.value.currentItem ?: return
        if (!item.isLive && item.episodeId != null) {
            val pos = mediaController?.currentPosition ?: return
            viewModelScope.launch {
                settingsDataStore.saveResumePosition(item.episodeId, pos)
            }
        }
    }

    private fun playNextInQueue() {
        val q = _playbackState.value.queue
        if (q.isNotEmpty()) {
            val nextItem = q.first()
            _playbackState.update { it.copy(queue = q.drop(1)) }
            playItem(nextItem)
        }
    }

    override fun onCleared() {
        progressTickerJob?.cancel()
        sleepTimerJob?.cancel()
        saveCurrentPosition()
        mediaControllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
