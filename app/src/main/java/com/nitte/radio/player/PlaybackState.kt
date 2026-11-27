package com.nitte.radio.player

import com.nitte.radio.data.model.PlaybackItem
import com.nitte.radio.data.model.StreamQuality

data class PlaybackState(
    val currentItem: PlaybackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val isLive: Boolean = false,
    val streamQuality: StreamQuality = StreamQuality.NORMAL,
    val sleepTimerMinutesRemaining: Int? = null,
    val queue: List<PlaybackItem> = emptyList(),
    val isMiniPlayerDismissed: Boolean = false,
    val isFullPlayerOpen: Boolean = false,
    val errorMessage: String? = null
)
