package com.nitte.radio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nitte.radio.data.preferences.SettingsDataStore
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.player.download.EpisodeDownloadManager
import com.nitte.radio.ui.components.AppBottomNavBar
import com.nitte.radio.ui.components.AppTopBar
import com.nitte.radio.ui.components.MiniPlayerBar
import com.nitte.radio.ui.navigation.AppNavGraph
import com.nitte.radio.ui.navigation.Screen
import com.nitte.radio.ui.screens.FullPlayerSheet
import com.nitte.radio.ui.theme.AppBackground
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.HeroGradient
import com.nitte.radio.ui.theme.NitteRadioTheme
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.TextOnPurple
import com.nitte.radio.ui.theme.TextOnPurpleSecondary
import com.nitte.radio.ui.theme.TextPrimary
import com.nitte.radio.ui.theme.TextSecondary
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val playerViewModel: PlayerViewModel by viewModels()

    @Inject
    lateinit var repository: RadioRepository

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    @Inject
    lateinit var downloadManager: EpisodeDownloadManager

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Notification permission handled
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request POST_NOTIFICATIONS on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            NitteRadioTheme {
                MainAppContent(
                    playerViewModel = playerViewModel,
                    repository = repository,
                    settingsDataStore = settingsDataStore,
                    downloadManager = downloadManager
                )
            }
        }
    }
}

@Composable
fun MainAppContent(
    playerViewModel: PlayerViewModel,
    repository: RadioRepository,
    settingsDataStore: SettingsDataStore,
    downloadManager: EpisodeDownloadManager
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val playbackState by playerViewModel.playbackState.collectAsState()
    val userProfile by repository.getUserProfile().collectAsState(initial = null)

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val isEpisodeDetail = currentRoute?.startsWith("episode_detail") == true

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isEpisodeDetail,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.width(300.dp)
            ) {
                // Drawer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeroGradient)
                        .statusBarsPadding()
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = userProfile?.avatarInitial ?: "R",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnPurple
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = userProfile?.name ?: "Rohan Shetty",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnPurple
                                )
                                Text(
                                    text = "NMAMIT Campus Radio",
                                    fontSize = 11.sp,
                                    color = TextOnPurpleSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Items
                val drawerNavItems = listOf(
                    DrawerItem("Home", Screen.Home.route, Icons.Default.Home),
                    DrawerItem("Live Radio & RJ Lineup", Screen.LiveRadio.route, Icons.Default.Radio),
                    DrawerItem("Student Podcasts", Screen.Podcasts.route, Icons.Default.Podcasts),
                    DrawerItem("Daily Playlist Voting", Screen.PlaylistVoting.route, Icons.Default.HowToVote),
                    DrawerItem("Your Library & Downloads", Screen.Library.route, Icons.Default.Favorite),
                    DrawerItem("Student Profile & Settings", Screen.Profile.route, Icons.Default.Person)
                )

                drawerNavItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (isSelected) PurplePrimary else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PurplePrimary else TextPrimary
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = PurplePrimary.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = BorderLight)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "About",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NMAMIT (Nitte) Campus Radio v1.0",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    AppTopBar(
                        title = if (isEpisodeDetail) "Episode" else "NITTE RADIO",
                        showBackButton = isEpisodeDetail,
                        onBackClick = { navController.popBackStack() },
                        onMenuClick = {
                            coroutineScope.launch { drawerState.open() }
                        }
                    )
                },
                bottomBar = {
                    // Persistent mini-player directly above bottom navigation bar
                    Column {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onPlayPauseClick = { playerViewModel.togglePlayPause() },
                            onCloseClick = { playerViewModel.dismissMiniPlayer() },
                            onPlayerBarClick = { playerViewModel.showFullPlayer() }
                        )
                        AppBottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { screen ->
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                },
                containerColor = AppBackground
            ) { innerPadding ->
                AppNavGraph(
                    navController = navController,
                    playerViewModel = playerViewModel,
                    repository = repository,
                    settingsDataStore = settingsDataStore,
                    downloadManager = downloadManager,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            // Full player overlay / bottom sheet (keeps playing across all navigation)
            FullPlayerSheet(
                playerViewModel = playerViewModel,
                repository = repository
            )
        }
    }
}

private data class DrawerItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)
