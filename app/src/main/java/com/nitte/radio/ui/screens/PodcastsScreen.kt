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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PodcastsScreen(
    playerViewModel: PlayerViewModel,
    repository: RadioRepository,
    downloadManager: EpisodeDownloadManager,
    onNavigateToEpisodeDetail: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Fests", "Placements", "Tech")

    val allEpisodes by repository.getEpisodes().collectAsState(initial = emptyList())
    val featuredEpisode by repository.getFeaturedEpisode().collectAsState(initial = null)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val filteredEpisodes = allEpisodes.filter { ep ->
        val matchesCategory = if (selectedCategory == "All") true else ep.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = if (searchQuery.isBlank()) true else {
            ep.title.contains(searchQuery, ignoreCase = true) ||
                    ep.host.contains(searchQuery, ignoreCase = true) ||
                    ep.showName.contains(searchQuery, ignoreCase = true)
        }
        matchesCategory && matchesSearch
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. HEADER ---
        item {
            Column {
                Text(
                    text = "Student podcasts",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Fresh voices. Real campus stories.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary
                )
            }
        }

        // --- 2. SEARCH BAR ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SearchBarBg)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    textStyle = TextStyle(
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(PurplePrimary),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search episodes or hosts",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }

        // --- 3. CATEGORY CHIPS ---
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PurplePrimary else SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) PurplePrimary else BorderLight,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else PurplePrimary
                        )
                    }
                }
            }
        }

        // --- 4. FEATURED CARD ---
        if (searchQuery.isBlank() && selectedCategory == "All" && featuredEpisode != null) {
            item {
                featuredEpisode?.let { feat ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
                            .clickable { onNavigateToEpisodeDetail(feat.id) },
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(106.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CardTintMusic),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = "Featured Podcast",
                                    tint = PurplePrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "FEATURED · ${feat.category.uppercase()}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PurplePrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = feat.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${feat.durationText}  ·  ${feat.dateText}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        playerViewModel.playEpisode(feat)
                                        playerViewModel.showFullPlayer()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Play",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 5. EXPLORE EPISODES HEADER ---
        item {
            Text(
                text = "Explore episodes",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // --- 6. EPISODE ROWS ---
        items(filteredEpisodes) { episode ->
            EpisodeRowItem(
                episode = episode,
                onRowClick = { onNavigateToEpisodeDetail(episode.id) },
                onBookmarkClick = {
                    coroutineScope.launch {
                        repository.toggleBookmark(episode.id)
                    }
                },
                onDownloadClick = {
                    coroutineScope.launch {
                        if (episode.isDownloaded) {
                            downloadManager.removeDownload(episode.id)
                            Toast.makeText(context, "Download removed", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Downloading ${episode.title}...", Toast.LENGTH_SHORT).show()
                            val res = downloadManager.downloadEpisode(episode)
                            if (res.isSuccess) {
                                Toast.makeText(context, "Downloaded for offline listening!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Download failed", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun EpisodeRowItem(
    episode: Episode,
    onRowClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            .clickable { onRowClick() },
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
                    contentDescription = "Podcast",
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
                    text = "with ${episode.host}  ·  ${episode.durationText}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            // Download Button
            IconButton(
                onClick = onDownloadClick,
                modifier = Modifier.size(34.dp)
            ) {
                if (episode.isDownloaded) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Downloaded",
                        tint = SuccessGreen,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download",
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Bookmark Button
            IconButton(
                onClick = onBookmarkClick,
                modifier = Modifier.size(34.dp)
            ) {
                if (episode.isSaved) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Saved",
                        tint = AccentOrange,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = PurplePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
