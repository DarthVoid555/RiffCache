package com.example.riffcache.ui.track

sealed class TrackEvent {
    data class QueryChanged(val text: String) : TrackEvent()
    object Refresh : TrackEvent()
    data class ToggleFavorite(val id: Long, val isFavorite: Boolean) : TrackEvent()  // ← было Int
}