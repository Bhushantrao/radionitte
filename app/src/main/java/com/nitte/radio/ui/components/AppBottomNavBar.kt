package com.nitte.radio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nitte.radio.ui.navigation.Screen
import com.nitte.radio.ui.theme.BorderLight
import com.nitte.radio.ui.theme.PurplePrimary
import com.nitte.radio.ui.theme.SurfaceLight
import com.nitte.radio.ui.theme.TextSecondary

sealed class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : BottomNavItem(Screen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Shows : BottomNavItem(Screen.Podcasts, "Shows", Icons.Filled.Radio, Icons.Outlined.Radio)
    data object Saved : BottomNavItem(Screen.Library, "Saved", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    data object Profile : BottomNavItem(Screen.Profile, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AppBottomNavBar(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Shows,
        BottomNavItem.Saved,
        BottomNavItem.Profile
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceLight)
    ) {
        HorizontalDivider(thickness = 1.dp, color = BorderLight)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = when (item.screen) {
                    is Screen.Home -> currentRoute == Screen.Home.route || currentRoute == Screen.LiveRadio.route || currentRoute == Screen.PlaylistVoting.route
                    is Screen.Podcasts -> currentRoute == Screen.Podcasts.route || currentRoute?.startsWith("episode_detail") == true
                    is Screen.Library -> currentRoute == Screen.Library.route
                    is Screen.Profile -> currentRoute == Screen.Profile.route
                    else -> false
                }

                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            onNavigate(item.screen)
                        }
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) PurplePrimary else TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) PurplePrimary else TextSecondary
                    )
                }
            }
        }
    }
}
