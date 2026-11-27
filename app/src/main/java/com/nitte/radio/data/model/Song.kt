package com.nitte.radio.data.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val voteCount: Int,
    val isVoted: Boolean = false,
    val audioUrl: String? = null,
    val rawResName: String? = null,
    val coverUrl: String? = null
)
