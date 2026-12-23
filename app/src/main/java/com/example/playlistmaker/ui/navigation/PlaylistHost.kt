package com.example.playlistmaker.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.model.Track
import com.example.playlistmaker.ui.main.MainScreen
import com.example.playlistmaker.ui.search.DetailsScreen
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.setting.SettingsScreen
import com.example.playlistmaker.ui.view_model.SearchViewModel

enum class Screen {
    MAIN,
    SEARCH,
    SETTINGS,
    DETAILS
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    searchViewModel: SearchViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playlistsClickedMessage = stringResource(R.string.playlists_clicked_message)
    val favoritesClickedMessage = stringResource(R.string.favorites_clicked_message)

    fun navigateToSearch() {
        navController.navigate(Screen.SEARCH.name) {
            launchSingleTop = true
        }
    }

    fun navigateToSettings() {
        navController.navigate(Screen.SETTINGS.name) {
            launchSingleTop = true
        }
    }

    fun navigateToDetails(track: Track) {
        navController.navigate("${Screen.DETAILS.name}/${track.id}") {
            launchSingleTop = true
        }
    }

    fun navigateBack() {
        if (
            navController.previousBackStackEntry != null &&
            navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
        ) {
            navController.popBackStack()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.MAIN.name,
        modifier = modifier
    ) {
        composable(route = Screen.MAIN.name) {
            MainScreen(
                onSearchClick = { navigateToSearch() },
                onPlaylistsClick = {
                    Toast.makeText(
                        context,
                        playlistsClickedMessage,
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onFavoritesClick = {
                    Toast.makeText(
                        context,
                        favoritesClickedMessage,
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onSettingsClick = { navigateToSettings() }
            )
        }

        composable(route = Screen.SEARCH.name) {
            SearchScreen(
                searchViewModel = searchViewModel,
                onTrackClick = { navigateToDetails(it) },
                onBackClick = { navigateBack() }
            )
        }

        composable(
            route = "${Screen.DETAILS.name}/{trackId}",
            arguments = listOf(navArgument("trackId") { type = NavType.LongType })
        ) { backStackEntry ->
            val trackId = backStackEntry.arguments?.getLong("trackId")
            val track = trackId?.let(searchViewModel::findTrackById)
            if (track != null) {
                DetailsScreen(track = track)
            }
        }

        composable(route = Screen.SETTINGS.name) {
            SettingsScreen(
                onBackClick = { navigateBack() }
            )
        }
    }
}