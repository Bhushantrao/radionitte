package com.nitte.radio.ui.navigation

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Home")
    data object LiveRadio : Screen("live_radio", "Live Radio")
    data object Podcasts : Screen("podcasts", "Shows")
    data object EpisodeDetail : Screen("episode_detail/{episodeId}", "Episode Detail") {
        fun createRoute(episodeId: String) = "episode_detail/$episodeId"
    }
    data object PlaylistVoting : Screen("playlist_voting", "Playlist Voting")
    data object Library : Screen("library", "Saved")
    data object Profile : Screen("profile", "Profile")
}
