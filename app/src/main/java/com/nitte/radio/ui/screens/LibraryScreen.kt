package com.nitte.radio.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.data.model.Episode
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.player.download.EpisodeDownloadManager
import com.nitte.radio.ui.theme.AccentOrange
import com.nitte.radio.ui.theme.AppBackground
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.CardTintMusic
import com.nitte.radio.ui.theme.CardTintPodcast
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.SearchBarBg
import com.nitte.radio.ui.theme.SuccessGreen
import com.nitte.radio.ui.theme.SuccessGreenBg
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.SurfaceVariantLight
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary
import kotlinx.coroutines.launch

enum class LibraryTab {
    SAVED, DOWNLOADS, RECENT
}

@Composable
fun LibraryScreen(
    playerViewModel: PlayerViewModel,
    repository: RadioRepository,
    downloadManager: EpisodeDownloadManager,
    onNavigateToEpisodeDetail: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(LibraryTab.DOWNLOADS) }
    var showManageDialog by remember { mutableStateOf(false) }

    val savedEpisodes by repository.getSavedEpisodes().collectAsState(initial = emptyList())
    val downloadedEpisodes by repository.getDownloadedEpisodes().collectAsState(initial = emptyList())
    val recentlyPlayed by repository.getRecentlyPlayed().collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val totalStorageUsed = downloadManager.getTotalStorageUsedMb()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. TITLE HEADER ---
        item {
            Column {
                Text(
                    text = "Your library",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Keep your favourite campus moments close.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary
                )
            }
        }

        // --- 2. SEGMENTED TABS ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SearchBarBg)
                    .padding(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LibraryTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val title = when (tab) {
                            LibraryTab.SAVED -> "Saved"
                            LibraryTab.DOWNLOADS -> "Downloads"
                            LibraryTab.RECENT -> "Recent"
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isSelected) SurfaceLight else Color.Transparent)
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) BorderLight else Color.Transparent,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { selectedTab = tab },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) PurplePrimary else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // --- 3. SUBTITLE INFO BAR (FOR DOWNLOADS) ---
        if (selectedTab == LibraryTab.DOWNLOADS) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${downloadedEpisodes.size} episodes  ·  ${totalStorageUsed.toInt()} MB",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Available offline",
                            tint = SuccessGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Available offline",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }
                }
            }
        }

        // --- 4. LIST ITEMS BASED ON SELECTED TAB ---
        when (selectedTab) {
            LibraryTab.DOWNLOADS -> {
                if (downloadedEpisodes.isEmpty()) {
                    item {
                        EmptyLibraryState(
                            message = "No downloaded episodes yet.\nTap ⬇ on any episode to listen offline!"
                        )
                    }
                } else {
                    items(downloadedEpisodes) { ep ->
                        LibraryEpisodeCard(
                            episode = ep,
                            showOfflineBadge = true,
                            onClick = { onNavigateToEpisodeDetail(ep.id) },
                            onPlayClick = {
                                playerViewModel.playEpisode(ep)
                                playerViewModel.showFullPlayer()
                            }
                        )
                    }
                }
            }
            LibraryTab.SAVED -> {
                if (savedEpisodes.isEmpty()) {
                    item {
                        EmptyLibraryState(
                            message = "No saved episodes yet.\nTap ★ on episodes you love to find them here!"
                        )
                    }
                } else {
                    items(savedEpisodes) { ep ->
                        LibraryEpisodeCard(
                            episode = ep,
                            showOfflineBadge = ep.isDownloaded,
                            onClick = { onNavigateToEpisodeDetail(ep.id) },
                            onPlayClick = {
                                playerViewModel.playEpisode(ep)
                                playerViewModel.showFullPlayer()
                            }
                        )
                    }
                }
            }
            LibraryTab.RECENT -> {
                if (recentlyPlayed.isEmpty()) {
                    item {
                        EmptyLibraryState(
                            message = "No listening history yet.\nTune into live campus radio or podcasts!"
                        )
                    }
                } else {
                    items(recentlyPlayed) { item ->
                        RecentPlayedCard(
                            title = item.title,
                            subtitle = item.subtitle,
                            isLive = item.isLive,
                            onClick = {
                                if (item.episodeId != null) {
                                    onNavigateToEpisodeDetail(item.episodeId)
                                }
                            }
                        )
                    }
                }
            }
        }

        // --- 5. STORAGE USED SECTION ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Storage used",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Manage  ›",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurplePrimary,
                            modifier = Modifier.clickable { showManageDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${totalStorageUsed.toInt()} MB of 2 GB  ·  downloads on Wi-Fi only",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress bar
                    val fraction = (totalStorageUsed / 2048.0).toFloat().coerceIn(0.02f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(SurfaceVariantLight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = fraction)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(PurplePrimary)
                        )
                    }
                }
            }
        }
    }

    // Manage Storage Dialog
    if (showManageDialog) {
        AlertDialog(
            onDismissRequest = { showManageDialog = false },
            title = {
                Text(text = "Manage Downloads", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "You are currently using ${totalStorageUsed.toInt()} MB for ${downloadedEpisodes.size} offline episodes. Would you like to clear all downloaded files to reclaim space?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            downloadManager.clearAllDownloads()
                            showManageDialog = false
                            Toast.makeText(context, "All downloads deleted", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.85f))
                ) {
                    Text("Delete All Downloads")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun LibraryEpisodeCard(
    episode: Episode,
    showOfflineBadge: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (episode.id.hashCode() % 2 == 0) CardTintMusic else CardTintPodcast),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Episode",
                    tint = PurplePrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = episode.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${episode.showName}  ·  ${episode.durationText}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            if (showOfflineBadge) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreenBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "OFFLINE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SuccessGreen,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun RecentPlayedCard(
    title: String,
    subtitle: String,
    isLive: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceVariantLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Played",
                    tint = PurplePrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary
                )
            }

            if (isLive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PurplePrimary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "LIVE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurplePrimary
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 13.sp,
            color = TextSecondary,
            lineHeight = 20.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
