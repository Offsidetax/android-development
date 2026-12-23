package com.example.playlistmaker.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.ui.search.DetailsScreen
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme
import com.example.playlistmaker.ui.view_model.TrackViewModel

class TrackActivity : ComponentActivity() {

    private val viewModel: TrackViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlaylistMakerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TrackScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun TrackScreen(viewModel: TrackViewModel) {
    val screenState by viewModel.screenState.collectAsState()

    when (val state = screenState) {
        is TrackViewModel.TrackScreenState.Initial -> {
            LoadingContent(
                onLoadClick = { viewModel.loadTrack(trackId = 123L) },
                text = "Нажмите кнопку для загрузки",
                showProgressBar = false
            )
        }
        is TrackViewModel.TrackScreenState.Loading -> {
            LoadingContent(
                onLoadClick = { viewModel.loadTrack(trackId = 123L) },
                text = "Загрузка...",
                showProgressBar = true
            )
        }
        is TrackViewModel.TrackScreenState.Content -> {
            DetailsScreen(track = state.track)
        }
    }
}

@Composable
private fun LoadingContent(
    onLoadClick: () -> Unit,
    text: String,
    showProgressBar: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = onLoadClick) {
            Text("Загрузить трек")
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (showProgressBar) {
            CircularProgressIndicator(modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(text)
    }
}