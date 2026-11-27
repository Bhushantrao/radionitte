package com.nitte.radio.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.data.model.StreamQuality
import com.nitte.radio.data.preferences.NotificationSettings
import com.nitte.radio.data.preferences.SettingsDataStore
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.player.download.EpisodeDownloadManager
import com.nitte.radio.ui.theme.AccentOrange
import com.nitte.radio.ui.theme.AppBackground
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.HeroGradient
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.TextOnPurple
import com.nitte.radio.ui.theme.TextOnPurpleSecondary
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    repository: RadioRepository,
    settingsDataStore: SettingsDataStore,
    downloadManager: EpisodeDownloadManager,
    playerViewModel: PlayerViewModel
) {
    val userProfile by repository.getUserProfile().collectAsState(initial = null)
    val notifSettings by settingsDataStore.notificationSettingsFlow.collectAsState(initial = NotificationSettings())
    val wifiOnly by settingsDataStore.wifiOnlyDownloadsFlow.collectAsState(initial = true)
    val streamQuality by settingsDataStore.streamQualityFlow.collectAsState(initial = StreamQuality.NORMAL)

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showManageStorageDialog by remember { mutableStateOf(false) }

    val totalStorageUsed = downloadManager.getTotalStorageUsedMb()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- 1. USER PROFILE HERO CARD ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(HeroGradient)
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar Circle
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userProfile?.avatarInitial ?: "R",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextOnPurple
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile?.name ?: "Rohan Shetty",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextOnPurple
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userProfile?.title ?: "3rd-year CSE  ·  Day scholar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextOnPurpleSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Edit Profile Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentOrange)
                        .clickable { showEditProfileDialog = true }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Edit profile",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. STATS ROW (3 CARDS) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 1: Votes cast
            ProfileStatCard(
                value = (userProfile?.votesCast ?: 18).toString(),
                label = "Votes cast",
                modifier = Modifier.weight(1f)
            )

            // Card 2: Saved
            ProfileStatCard(
                value = (userProfile?.savedCount ?: 12).toString(),
                label = "Saved",
                modifier = Modifier.weight(1f)
            )

            // Card 3: Downloads
            ProfileStatCard(
                value = (userProfile?.downloadCount ?: 3).toString(),
                label = "Downloads",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 3. NOTIFICATIONS SECTION ---
        Text(
            text = "Notifications",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Text(
            text = "You choose what you get",
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                NotificationToggleRow(
                    title = "Going live alerts",
                    description = "Only for shows you saved",
                    checked = notifSettings.goingLiveAlerts,
                    onCheckedChange = {
                        coroutineScope.launch {
                            settingsDataStore.updateNotificationSetting("going_live", it)
                        }
                    }
                )

                NotificationToggleRow(
                    title = "New episodes",
                    description = "From saved shows and RJs",
                    checked = notifSettings.newEpisodes,
                    onCheckedChange = {
                        coroutineScope.launch {
                            settingsDataStore.updateNotificationSetting("new_episodes", it)
                        }
                    }
                )

                NotificationToggleRow(
                    title = "Daily playlist reminder",
                    description = "7 PM, before voting closes",
                    checked = notifSettings.dailyPlaylistReminder,
                    onCheckedChange = {
                        coroutineScope.launch {
                            settingsDataStore.updateNotificationSetting("playlist", it)
                        }
                    }
                )

                NotificationToggleRow(
                    title = "Fest & placement updates",
                    description = "Campus announcements",
                    checked = notifSettings.festPlacementUpdates,
                    onCheckedChange = {
                        coroutineScope.launch {
                            settingsDataStore.updateNotificationSetting("fest", it)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 4. PLAYBACK & STORAGE SECTION ---
        Text(
            text = "Playback & storage",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                // Stream Quality
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showQualityDialog = true }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stream quality",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${streamQuality.name.lowercase().replaceFirstChar { it.uppercase() }}  ›",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurplePrimary
                    )
                }

                // Download on Wi-Fi only
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Download on Wi-Fi only",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Switch(
                        checked = wifiOnly,
                        onCheckedChange = {
                            coroutineScope.launch {
                                settingsDataStore.setWifiOnlyDownloads(it)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PurplePrimary
                        )
                    )
                }

                // Storage used
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showManageStorageDialog = true }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Storage used",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${totalStorageUsed.toInt()} MB · ${userProfile?.downloadCount ?: 3} episodes",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = "Manage  ›",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurplePrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(userProfile?.name ?: "") }
        var tempBranch by remember { mutableStateOf(userProfile?.title ?: "") }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Student Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tempBranch,
                        onValueChange = { tempBranch = it },
                        label = { Text("Branch & Year") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            repository.updateUserProfile(tempName, tempBranch)
                            showEditProfileDialog = false
                            Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Stream Quality Dialog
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
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = q.label, fontSize = 14.sp)
                            if (streamQuality == q) {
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

    // Manage Storage Dialog
    if (showManageStorageDialog) {
        AlertDialog(
            onDismissRequest = { showManageStorageDialog = false },
            title = { Text("Manage Downloads", fontWeight = FontWeight.Bold) },
            text = {
                Text("Would you like to remove all offline downloads (${totalStorageUsed.toInt()} MB) to free up storage?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            downloadManager.clearAllDownloads()
                            showManageStorageDialog = false
                            Toast.makeText(context, "Downloads cleared", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.85f))
                ) {
                    Text("Clear Downloads")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManageStorageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PurplePrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun NotificationToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = description,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PurplePrimary
            )
        )
    }
}
