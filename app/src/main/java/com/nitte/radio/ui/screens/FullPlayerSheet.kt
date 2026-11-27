package com.nitte.radio.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.data.model.StreamQuality
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.ui.theme.AccentOrange
import com.nitte.radio.ui.theme.HeroGradient
import com.nitte.radio.ui.theme.LiveBadgeOrange
import com.nitte.radio.ui.theme.PlayerBackgroundGradient
import com.nitte.radio.ui.theme.PlayerCardBg
import com.nitte.radio.ui.theme.PlayerControlBg
import com.nitte.radio.ui.theme.PlayerTagColor
import com.nitte.radio.ui.theme.PlayerTextPrimary
import com.nitte.radio.ui.theme.PlayerTextSecondary
import com.nitte.radio.ui.theme.PurplePrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerSheet(
    playerViewModel: PlayerViewModel,
    repository: RadioRepository
) {
    val playbackState by playerViewModel.playbackState.collectAsState()
    val currentItem = playbackState.currentItem ?: return

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var showQualityDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showQueueDialog by remember { mutableStateOf(false) }

    val isSaved by if (currentItem.episodeId != null) {
        repository.isEpisodeBookmarked(currentItem.episodeId).collectAsState(initial = false)
    } else {
        remember { mutableStateOf(false) }
    }

    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderTempPosition by remember { mutableFloatStateOf(0f) }

    AnimatedVisibility(
        visible = playbackState.isFullPlayerOpen,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PlayerBackgroundGradient)
                .statusBarsPadding()
                .draggable(
                    state = rememberDraggableState { delta ->
                        if (delta > 25) {
                            playerViewModel.hideFullPlayer()
                        }
                    },
                    orientation = Orientation.Vertical
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // --- 1. TOP HEADER ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { playerViewModel.hideFullPlayer() }) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Minimise",
                            tint = PlayerTextPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "NOW PLAYING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlayerTagColor,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "from ${currentItem.sourceCategory}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = PlayerTextSecondary
                        )
                    }

                    IconButton(onClick = { showQualityDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = PlayerTextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- 2. ARTWORK ---
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(HeroGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Artwork",
                        tint = Color.White,
                        modifier = Modifier.size(80.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // --- 3. TITLE & HEART ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentItem.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlayerTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentItem.subtitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = PlayerTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            if (currentItem.episodeId != null) {
                                coroutineScope.launch {
                                    repository.toggleBookmark(currentItem.episodeId)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isSaved) AccentOrange else PlayerTextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- 4. SCRUBBER / PROGRESS OR LIVE TAG ---
                if (currentItem.isLive) {
                    // LIVE BROADCAST indicator instead of scrubber
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PlayerCardBg)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "● LIVE BROADCAST",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LiveBadgeOrange,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• High Definition Stream",
                                fontSize = 11.sp,
                                color = PlayerTextSecondary
                            )
                        }
                    }
                } else {
                    // Podcast scrubber
                    val currentPos = if (isDraggingSlider) sliderTempPosition.toLong() else playbackState.currentPositionMs
                    val totalDuration = playbackState.durationMs.coerceAtLeast(1L)

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = currentPos.toFloat(),
                            onValueChange = {
                                isDraggingSlider = true
                                sliderTempPosition = it
                            },
                            onValueChangeFinished = {
                                playerViewModel.seekTo(sliderTempPosition.toLong())
                                isDraggingSlider = false
                            },
                            valueRange = 0f..totalDuration.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = AccentOrange,
                                activeTrackColor = AccentOrange,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val posMin = (currentPos / 60000).toInt()
                            val posSec = ((currentPos % 60000) / 1000).toInt()
                            val durMin = (totalDuration / 60000).toInt()
                            val durSec = ((totalDuration % 60000) / 1000).toInt()

                            Text(
                                text = "%d:%02d".format(posMin, posSec),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PlayerTextSecondary
                            )
                            Text(
                                text = "%d:%02d".format(durMin, durSec),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PlayerTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- 5. MAIN CONTROLS ROW ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Skip -15s
                    IconButton(
                        onClick = { playerViewModel.skipBackward15() },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.FastRewind,
                                contentDescription = "Back 15s",
                                tint = PlayerTextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "15",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PlayerTextSecondary
                            )
                        }
                    }

                    // Previous
                    IconButton(
                        onClick = { playerViewModel.skipBackward15() },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            tint = PlayerTextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Big Play / Pause Button
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { playerViewModel.togglePlayPause() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (playbackState.isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = PurplePrimary,
                                strokeWidth = 3.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = PurplePrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Next
                    IconButton(
                        onClick = { playerViewModel.skipForward15() },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = PlayerTextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Skip +15s
                    IconButton(
                        onClick = { playerViewModel.skipForward15() },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.FastForward,
                                contentDescription = "Forward 15s",
                                tint = PlayerTextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "15",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PlayerTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // --- 6. 3 PILL ACTIONS: QUALITY, SLEEP TIMER, QUEUE ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quality Pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(PlayerControlBg)
                            .clickable { showQualityDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Quality ▾",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlayerTextPrimary
                        )
                    }

                    // Sleep Timer Pill
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(PlayerControlBg)
                            .clickable { showSleepTimerDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bedtime,
                                contentDescription = "Sleep timer",
                                tint = PlayerTextPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (playbackState.sleepTimerMinutesRemaining != null) {
                                    "${playbackState.sleepTimerMinutesRemaining}m left"
                                } else {
                                    "Sleep timer"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PlayerTextPrimary
                            )
                        }
                    }

                    // Queue Pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(PlayerControlBg)
                            .clickable { showQueueDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "Queue",
                                tint = PlayerTextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Queue",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PlayerTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- 7. UP NEXT PREVIEW CARD ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(PlayerCardBg)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = "UP NEXT",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlayerTagColor,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tech Talks · with MCA Club",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlayerTextPrimary
                        )
                        Text(
                            text = "24 min  ·  Next in playlist",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = PlayerTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // --- 8. BOTTOM MINIMISE HINT ---
                Text(
                    text = "Swipe down to minimise · audio keeps playing",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // --- DIALOGS ---

    // Quality Selector Dialog
    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Stream Quality", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    StreamQuality.entries.forEach { q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playerViewModel.setStreamQuality(q)
                                    showQualityDialog = false
                                    Toast.makeText(context, "Quality set to ${q.label}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = q.label, fontSize = 14.sp)
                            if (playbackState.streamQuality == q) {
                                Text(text = "✓", color = PurplePrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Sleep Timer Dialog
    if (showSleepTimerDialog) {
        val timerOptions = listOf(15, 30, 45, 60)
        AlertDialog(
            onDismissRequest = { showSleepTimerDialog = false },
            title = { Text("Sleep Timer", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    if (playbackState.sleepTimerMinutesRemaining != null) {
                        TextButton(
                            onClick = {
                                playerViewModel.cancelSleepTimer()
                                showSleepTimerDialog = false
                                Toast.makeText(context, "Sleep timer turned off", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Turn off timer", color = Color.Red)
                        }
                    }
                    timerOptions.forEach { mins ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playerViewModel.setSleepTimer(mins)
                                    showSleepTimerDialog = false
                                    Toast.makeText(context, "Timer set for $mins minutes", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 12.dp)
                        ) {
                            Text(text = "$mins minutes", fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepTimerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Queue Dialog
    if (showQueueDialog) {
        AlertDialog(
            onDismissRequest = { showQueueDialog = false },
            title = { Text("Upcoming Queue", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "1. Tech Talks (MCA Club)\n2. The Nitte Edit (Student RJ)\n3. Golden Hour (JVKE)",
                        fontSize = 13.sp,
                        lineHeight = 22.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQueueDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
