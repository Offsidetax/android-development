package com.example.playlistmaker.data.network

import com.example.playlistmaker.data.NetworkClient
import com.example.playlistmaker.data.dto.TrackDto
import com.example.playlistmaker.data.dto.TracksSearchRequest
import com.example.playlistmaker.data.dto.TracksSearchResponse
import com.example.playlistmaker.domain.api.TracksRepository
import com.example.playlistmaker.domain.model.Track
import kotlinx.coroutines.delay
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient
) : TracksRepository {

    private val tracksDto = listOf(
        TrackDto(1, "Yesterday (Remastered 2009)", "The Beatles", 125000L),
        TrackDto(2, "Here Comes The Sun (Remastered...)", "The Beatles", 187000L),
        TrackDto(3, "No Reply", "The Beatles", 152000L),
        TrackDto(4, "Let It Be", "The Beatles", 243000L),
        TrackDto(5, "Girl", "The Beatles", 138000L),
        TrackDto(6, "Michelle", "The Beatles", 167000L),
        TrackDto(7, "Eleanor Rigby", "The Beatles", 198000L),
        TrackDto(8, "Come Together", "The Beatles", 259000L),
        TrackDto(9, "Me Against the Music (feat. Madonna)", "Britney Spears", 223000L),
        TrackDto(10, "Bad Romance", "Lady Gaga", 294000L),
        TrackDto(11, "Into You", "Ariana Grande", 244000L),
        TrackDto(12, "Melatonin", "Tinashe", 190000L),
        TrackDto(13, "Instant Crush (feat. Julian Casablancas)", "Daft Punk", 337000L),
        TrackDto(14, "Feel Special", "TWICE", 207000L)
    )

    override fun searchTracks(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        return if (response.resultCode == 200 && response is TracksSearchResponse) {
            response.results.map(::mapTrackDtoToTrack)
        } else {
            emptyList()
        }
    }

    override suspend fun loadTrackDetail(trackId: Long): Track {
        delay(3000L)
        return tracksDto.find { it.id == trackId }?.let(::mapTrackDtoToTrack)
            ?: Track(
                id = trackId,
                trackName = "Test Track",
                artistName = "Test Artist",
                trackTime = "03:45"
            )
    }

    override suspend fun searchTracksContains(expression: String): List<Track> {
        delay(3000L)
        return tracksDto
            .filter { track ->
                track.trackName.contains(expression, ignoreCase = true) ||
                        track.artistName.contains(expression, ignoreCase = true)
            }
            .map(::mapTrackDtoToTrack)
    }

    private fun mapTrackDtoToTrack(trackDto: TrackDto): Track {
        val seconds = trackDto.trackTimeMillis / 1000
        val minutes = seconds / 60
        val trackTime = String.format(Locale.ROOT, "%02d:%02d", minutes, seconds % 60)
        return Track(
            id = trackDto.id,
            trackName = trackDto.trackName,
            artistName = trackDto.artistName,
            trackTime = trackTime
        )
    }
}