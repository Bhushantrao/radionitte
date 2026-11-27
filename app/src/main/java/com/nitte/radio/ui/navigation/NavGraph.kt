package com.nitte.radio.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nitte.radio.data.preferences.SettingsDataStore
import com.nitte.radio.data.repository.RadioRepository
import com.nitte.radio.player.PlayerViewModel
import com.nitte.radio.player.download.EpisodeDownloadManager
import com.nitte.radio.ui.screens.EpisodeDetailScreen
import com.nitte.radio.ui.screens.HomeScreen
import com.nitte.radio.ui.screens.LibraryScreen
import com.nitte.radio.ui.screens.LiveRadioScreen
import com.nitte.radio.ui.screens.PlaylistVotingScreen
import com.nitte.radio.ui.screens.PodcastsScreen
import com.nitte.radio.ui.screens.ProfileScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    repository: RadioRepository,
    settingsDataStore: SettingsDataStore,
    downloadManager: EpisodeDownloadManager,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                playerViewModel = playerViewModel,
                repository = repository,
                onNavigateToLiveRadio = { navController.navigate(Screen.LiveRadio.route) },
                onNavigateToPodcasts = { navController.navigate(Screen.Podcasts.route) },
                onNavigateToPlaylistVoting = { navController.navigate(Screen.PlaylistVoting.route) },
                onNavigateToEpisodeDetail = { id ->
                    navController.navigate(Screen.EpisodeDetail.createRoute(id))
                }
            )
        }

        composable(Screen.LiveRadio.route) {
            LiveRadioScreen(
                playerViewModel = playerViewModel,
                repository = repository
            )
        }

        composable(Screen.Podcasts.route) {
            PodcastsScreen(
                playerViewModel = playerViewModel,
                repository = repository,
                downloadManager = downloadManager,
                onNavigateToEpisodeDetail = { id ->
                    navController.navigate(Screen.EpisodeDetail.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.EpisodeDetail.route,
            arguments = listOf(navArgument("episodeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val episodeId = backStackEntry.arguments?.getString("episodeId") ?: ""
            EpisodeDetailScreen(
                episodeId = episodeId,
                playerViewModel = playerViewModel,
                repository = repository,
                downloadManager = downloadManager,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PlaylistVoting.route) {
            PlaylistVotingScreen(
                repository = repository
            )
        }

        composable(Screen.Library.route) {
            LibraryScreen(
                playerViewModel = playerViewModel,
                repository = repository,
                downloadManager = downloadManager,
                onNavigateToEpisodeDetail = { id ->
                    navController.navigate(Screen.EpisodeDetail.createRoute(id))
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                repository = repository,
                settingsDataStore = settingsDataStore,
                downloadManager = downloadManager,
                playerViewModel = playerViewModel
            )
        }
    }
}
