package com.nitte.radio.data.model

data class PlaybackItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val mediaUri: String,
    val isLive: Boolean = false,
    val durationMs: Long = 0L,
    val sourceCategory: String = if (isLive) "Live radio" else "Student podcasts",
    val imageUrl: String? = null,
    val rawResName: String? = null,
    val episodeId: String? = null,
    val channelType: ChannelType? = null
)
