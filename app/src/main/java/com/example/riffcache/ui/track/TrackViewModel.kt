package com.example.riffcache.ui.track

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.riffcache.data.local.AppDatabase
import com.example.riffcache.data.model.CachedTrack
import com.example.riffcache.data.model.Result
import com.example.riffcache.data.remote.NetworkClient
import com.example.riffcache.data.repository.TrackRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrackViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = TrackRepository(
        dao = AppDatabase.getInstance(app.applicationContext).trackDao(),
        api = NetworkClient.api
    )

    private val _uiState = MutableStateFlow(TrackUiState())
    val uiState: StateFlow<TrackUiState> = _uiState.asStateFlow()

    private val _favorites = MutableStateFlow<List<CachedTrack>>(emptyList())
    val favorites: StateFlow<List<CachedTrack>> = _favorites.asStateFlow()

    private var collectJob: Job? = null

    init {
        load(_uiState.value.query)
        viewModelScope.launch {
            repository.getFavorites().collect { list -> _favorites.update { list } }
        }
    }

    fun onEvent(event: TrackEvent) {
        when (event) {
            is TrackEvent.QueryChanged -> _uiState.update { it.copy(query = event.text) }
            is TrackEvent.Refresh -> load(_uiState.value.query)
            is TrackEvent.ToggleFavorite -> viewModelScope.launch {
                repository.setFavorite(event.id, event.isFavorite)
            }
        }
    }

    fun getTrackById(trackId: Long): Flow<CachedTrack?> = repository.getTrackById(trackId)

    private fun load(query: String) {
        collectJob?.cancel()
        collectJob = viewModelScope.launch {
            repository.getTracks(query).collect { list ->
                _uiState.update { it.copy(tracks = list, isLoading = false) }
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.refresh(query)) {
                is Result.Error -> _uiState.update { it.copy(errorMessage = result.message, isLoading = false) }
                else -> { }
            }
        }
    }
}