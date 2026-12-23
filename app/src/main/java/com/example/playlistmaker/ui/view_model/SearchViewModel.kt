package com.example.playlistmaker.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.api.TracksRepository
import com.example.playlistmaker.domain.model.Track
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val trackRepository: TracksRepository
) : ViewModel() {

    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState: StateFlow<SearchState> = _searchScreenState.asStateFlow()

    private var searchJob: Job? = null

    fun searchTracks(query: String) {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) {
            clearSearch()
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchScreenState.value = SearchState.Searching
            try {
                val result = trackRepository.searchTracksContains(normalizedQuery)
                _searchScreenState.value = SearchState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _searchScreenState.value = SearchState.Fail(
                    e.message ?: "Неизвестная ошибка при поиске"
                )
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        searchJob = null
        _searchScreenState.value = SearchState.Initial
    }

    fun findTrackById(trackId: Long): Track? {
        val currentState = _searchScreenState.value
        return if (currentState is SearchState.Success) {
            currentState.foundList.find { it.id == trackId }
        } else {
            null
        }
    }
}