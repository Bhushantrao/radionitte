package com.nitte.radio.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.Config
import com.nitte.radio.data.model.Song
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.ui.theme.AccentOrange
import com.nitte.radio.ui.theme.AppBackground
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.HeroGradient
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.SurfaceVariantLight
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun PlaylistVotingScreen(
    repository: RadioRepository
) {
    val songs by repository.getSongs().collectAsState(initial = emptyList())
    val userVoteCount by repository.getUserVoteCount().collectAsState(initial = 0)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Calculate hours remaining until 8 PM
    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val hoursRemaining = if (currentHour < Config.VOTING_CLOSE_HOUR) {
        Config.VOTING_CLOSE_HOUR - currentHour
    } else {
        24 - currentHour + Config.VOTING_CLOSE_HOUR
    }

    val maxVotes = songs.maxOfOrNull { it.voteCount } ?: 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- 1. TITLE HEADER ---
        Text(
            text = "Your daily playlist",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Help choose what the campus hears next.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. COUNTDOWN BANNER CARD ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(HeroGradient)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VOTE FOR TOMORROW'S MIX",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "⏱  Voting closes at 8 PM",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Remaining Time Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(AccentOrange)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$hoursRemaining h left",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 3. SUBHEADER: VOTES USED ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Popular choices",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "$userVoteCount of ${Config.MAX_VOTES_PER_USER} votes used",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PurplePrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 4. SONG VOTING CARDS ---
        songs.forEachIndexed { index, song ->
            SongVotingCard(
                rank = index + 1,
                song = song,
                maxVotes = maxVotes,
                onVoteToggle = {
                    coroutineScope.launch {
                        val result = repository.toggleVote(song.id)
                        if (result.isFailure) {
                            Toast.makeText(
                                context,
                                result.exceptionOrNull()?.message ?: "Max votes reached",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 5. BOTTOM DISCLAIMER ---
        Text(
            text = "You can change your vote anytime before 8 PM",
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun SongVotingCard(
    rank: Int,
    song: Song,
    maxVotes: Int,
    onVoteToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (song.isVoted) 1.5.dp else 1.dp,
                color = if (song.isVoted) PurplePrimary else BorderLight,
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rank number
                Text(
                    text = rank.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    modifier = Modifier.width(18.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Song Artwork
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceVariantLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Song",
                        tint = PurplePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title & Votes
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${song.artist}  ·  ${song.voteCount} votes",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }

                // Vote / Voted Toggle Button
                if (song.isVoted) {
                    Button(
                        onClick = onVoteToggle,
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                        shape = RoundedCornerShape(15.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Voted",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Voted",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onVoteToggle,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PurplePrimary),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = SolidColor(PurplePrimary)),
                        shape = RoundedCornerShape(15.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Vote",
                            tint = PurplePrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Vote",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurplePrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vote progress bar
            val progressFraction = (song.voteCount.toFloat() / (maxVotes.coerceAtLeast(1) * 1.15f)).coerceIn(0.1f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(SurfaceVariantLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progressFraction)
                        .height(3.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(if (song.isVoted) AccentOrange else PurplePrimary.copy(alpha = 0.5f))
                )
            }
        }
    }
}
