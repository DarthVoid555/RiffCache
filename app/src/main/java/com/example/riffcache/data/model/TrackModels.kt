package com.example.riffcache.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class DeezerSearchResponse(
    val data: List<DeezerTrackDto>
)

data class DeezerTrackDto(
    val id: Long,
    val title: String,
    val preview: String?,
    val artist: ArtistDto,
    val album: AlbumDto
)

data class ArtistDto(val name: String)
data class AlbumDto(
    val title: String,
    val cover_big: String?
)

@Entity(tableName = "cached_tracks")
data class CachedTrack(
    @PrimaryKey val id: Long,
    val title: String,
    val artistName: String,
    val albumTitle: String,
    val coverUrl: String?,
    val previewUrl: String?,
    val isFavorite: Boolean = false,
    val queryTag: String = "default"
)

fun DeezerTrackDto.toCachedEntity(query: String) = CachedTrack(
    id = id,
    title = title,
    artistName = artist.name,
    albumTitle = album.title,
    coverUrl = album.cover_big,
    previewUrl = preview,
    queryTag = query
)