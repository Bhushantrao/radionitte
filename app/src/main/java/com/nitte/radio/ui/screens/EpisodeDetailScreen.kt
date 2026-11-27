package com.nitte.radio.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.player.download.EpisodeDownloadManager
import com.nitte.radio.ui.theme.AccentOrange
import com.nitte.radio.ui.theme.AppBackground
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.HeroGradient
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.SuccessGreen
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.SurfaceVariantLight
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun EpisodeDetailScreen(
    episodeId: String,
    playerViewModel: PlayerViewModel,
    repository: RadioRepository,
    downloadManager: EpisodeDownloadManager,
    onNavigateBack: () -> Unit
) {
    val episode by repository.getEpisodeById(episodeId).collectAsState(initial = null)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var isExpandedDescription by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. TOP BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = PurplePrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "Episode",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            IconButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, episode?.title ?: "Nitte Radio Episode")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Check out \"${episode?.title}\" by ${episode?.host} on Nitte Radio!\nhttps://nitteradio.nmamit.in/episode/$episodeId"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Episode"))
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.IosShare,
                    contentDescription = "Share",
                    tint = PurplePrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 2. COVER ARTWORK ---
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(HeroGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = "Cover",
                tint = Color.White,
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- 3. CATEGORY & TITLES ---
        Text(
            text = episode?.category?.uppercase() ?: "CAMPUS STORIES",
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PurplePrimary,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = episode?.title ?: "Hostel Diaries · Ep 4",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = episode?.let { "with ${it.host}  ·  ${it.durationText}  ·  ${it.dateText}" }
                ?: "with Ananya  ·  12 min  ·  Nov 18",
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // --- 4. PLAY EPISODE MAIN BUTTON ---
        Button(
            onClick = {
                episode?.let { ep ->
                    playerViewModel.playEpisode(ep)
                    playerViewModel.showFullPlayer()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Play episode",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- 5. ACTION ROW: DOWNLOAD / SAVE / SHARE ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Download Action
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    episode?.let { ep ->
                        coroutineScope.launch {
                            if (ep.isDownloaded) {
                                downloadManager.removeDownload(ep.id)
                                Toast.makeText(context, "Download removed", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Downloading...", Toast.LENGTH_SHORT).show()
                                val res = downloadManager.downloadEpisode(ep)
                                if (res.isSuccess) {
                                    Toast.makeText(context, "Downloaded for offline!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, res.exceptionOrNull()?.message ?: "Download failed", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (episode?.isDownloaded == true) SuccessGreen.copy(alpha = 0.15f) else SurfaceVariantLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (episode?.isDownloaded == true) Icons.Default.Check else Icons.Default.Download,
                        contentDescription = "Download",
                        tint = if (episode?.isDownloaded == true) SuccessGreen else PurplePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (episode?.isDownloaded == true) "Downloaded" else "Download",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (episode?.isDownloaded == true) SuccessGreen else TextSecondary
                )
            }

            // Save / Bookmark Action
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    episode?.let { ep ->
                        coroutineScope.launch {
                            repository.toggleBookmark(ep.id)
                        }
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (episode?.isSaved == true) AccentOrange.copy(alpha = 0.15f) else SurfaceVariantLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (episode?.isSaved == true) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (episode?.isSaved == true) AccentOrange else PurplePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (episode?.isSaved == true) "Saved" else "Save",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (episode?.isSaved == true) AccentOrange else TextSecondary
                )
            }

            // Share Action
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, episode?.title ?: "Nitte Radio Episode")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Check out \"${episode?.title}\" by ${episode?.host} on Nitte Radio!\nhttps://nitteradio.nmamit.in/episode/$episodeId"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Episode"))
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceVariantLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.IosShare,
                        contentDescription = "Share",
                        tint = PurplePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Share",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 6. ABOUT THIS EPISODE ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About this episode",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = episode?.description
                        ?: "Ananya and her roommates talk about late-night Maggi runs, mess menu debates and surviving the first hostel exam season.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 19.sp,
                    color = TextSecondary,
                    maxLines = if (isExpandedDescription) Int.MAX_VALUE else 3
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isExpandedDescription) "Show less" else "Read more",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary,
                    modifier = Modifier.clickable { isExpandedDescription = !isExpandedDescription }
                )
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}
