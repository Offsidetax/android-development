package com.example.playlistmaker

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle

enum class Screen {
    MAIN,
    SEARCH,
    SETTINGS
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playlistsClickedMessage = stringResource(R.string.playlists_clicked_message)
    val favoritesClickedMessage = stringResource(R.string.favorites_clicked_message)

    fun navigateToMain() {
        navController.navigate(Screen.MAIN.name) {
            popUpTo(Screen.MAIN.name) { inclusive = true }
            launchSingleTop = true
        }
    }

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
                onBackClick = { navigateBack() }
            )
        }

        composable(route = Screen.SETTINGS.name) {
            SettingsScreen(
                onBackClick = { navigateBack() }
            )
        }
    }
}
