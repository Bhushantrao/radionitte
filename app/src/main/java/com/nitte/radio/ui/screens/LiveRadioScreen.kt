package com.nitte.radio.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.data.model.ChannelType
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.ui.theme.AccentOrange
import com.nitte.radio.ui.theme.AppBackground
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.HeroGradient
import com.nitte.radio.ui.theme.LiveBadgeBg
import com.nitte.radio.ui.theme.LiveBadgeOrange
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.SuccessGreen
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary

@Composable
fun LiveRadioScreen(
    playerViewModel: PlayerViewModel,
    repository: RadioRepository
) {
    val liveChannels by repository.getLiveChannels().collectAsState(initial = emptyList())
    val selectedChannel by repository.getSelectedLiveChannel().collectAsState(initial = null)
    val playbackState by playerViewModel.playbackState.collectAsState()

    val isCurrentChannelPlaying = playbackState.isLive &&
            playbackState.isPlaying &&
            playbackState.currentItem?.channelType == selectedChannel?.type

    // Pulsing animation for the ON AIR indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Title Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Live radio",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "The sound of your campus",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Artwork Card
        Box(
            modifier = Modifier
                .size(width = 280.dp, height = 240.dp)
                .scale(if (isCurrentChannelPlaying) pulseScale else 1f)
                .clip(RoundedCornerShape(26.dp))
                .background(HeroGradient),
            contentAlignment = Alignment.Center
        ) {
            // ON AIR Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LiveBadgeBg)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "● ON AIR",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LiveBadgeOrange
                )
            }

            // Big musical note icon
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = "Radio Station",
                tint = Color.White,
                modifier = Modifier.size(54.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Show Name & RJ Info
        Text(
            text = selectedChannel?.showName ?: "Campus Beats",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedChannel?.let { "with ${it.rjName}  ·  ${it.timingText}" } ?: "with RJ Akash · 8–9 am",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Big Play/Pause Button
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PurplePrimary)
                .clickable {
                    if (playbackState.isLive && playbackState.currentItem?.channelType == selectedChannel?.type) {
                        playerViewModel.togglePlayPause()
                    } else {
                        selectedChannel?.let { playerViewModel.playLiveChannel(it) }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (playbackState.isBuffering && playbackState.isLive) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = Color.White,
                    strokeWidth = 3.dp
                )
            } else {
                Icon(
                    imageVector = if (isCurrentChannelPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isCurrentChannelPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Listener Count
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${selectedChannel?.listenerCount ?: 124} listening now",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Switch Channel Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Switch channel",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Channel Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                liveChannels.forEach { channel ->
                    val isSelected = selectedChannel?.type == channel.type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(if (isSelected) PurplePrimary else SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) PurplePrimary else BorderLight,
                                shape = RoundedCornerShape(17.dp)
                            )
                            .clickable {
                                playerViewModel.playLiveChannel(channel)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isSelected) {
                                Text(
                                    text = "◉  ",
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = channel.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else PurplePrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // RJ Schedule & Lineup Section
            Text(
                text = "RJ Schedule & Lineup",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            val rjSchedules by repository.getRJSchedule().collectAsState(initial = emptyList())
            rjSchedules.forEach { rj ->
                androidx.compose.material3.Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                        .clickable {
                            val matchingChannel = liveChannels.firstOrNull { it.type == rj.channelType } ?: liveChannels.first()
                            playerViewModel.playLiveChannel(matchingChannel)
                        },
                    colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = SurfaceLight),
                    elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (rj.isCurrentlyLive) SuccessGreen.copy(alpha = 0.15f) else com.nitte.radio.ui.theme.SurfaceVariantLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rj.rjName.replace("RJ ", "").take(1),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (rj.isCurrentlyLive) SuccessGreen else PurplePrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = rj.showName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                if (rj.isCurrentlyLive) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SuccessGreen)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "LIVE NOW",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${rj.rjName}  ·  ${rj.timingText} (${rj.daysText})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}
