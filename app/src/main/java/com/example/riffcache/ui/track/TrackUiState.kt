package com.example.riffcache.ui.track

import com.example.riffcache.data.model.CachedTrack

data class TrackUiState(
    val isLoading: Boolean = false,
    val tracks: List<CachedTrack> = emptyList(),
    val errorMessage: String? = null,
    val query: String = "doom metal"
)