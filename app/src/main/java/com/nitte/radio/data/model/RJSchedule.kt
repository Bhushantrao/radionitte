package com.nitte.radio.data.model

data class RJSchedule(
    val id: String,
    val rjName: String,
    val showName: String,
    val timingText: String,
    val daysText: String,
    val description: String,
    val isCurrentlyLive: Boolean = false,
    val channelType: ChannelType = ChannelType.MAIN
)
