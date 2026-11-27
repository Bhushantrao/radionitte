package com.nitte.radio.data.model

enum class ChannelType {
    MAIN, EVENTS, MUSIC
}

data class LiveChannel(
    val type: ChannelType,
    val name: String,
    val showName: String,
    val rjName: String,
    val timingText: String,
    val listenerCount: Int,
    val streamUrl: String,
    val rawResName: String? = null,
    val bannerText: String = "ON AIR"
)
