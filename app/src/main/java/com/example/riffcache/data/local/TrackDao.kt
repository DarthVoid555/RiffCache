package com.example.riffcache.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.riffcache.data.model.CachedTrack
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<CachedTrack>)

    @Query("SELECT * FROM cached_tracks WHERE queryTag = :query")
    fun getTracksByQuery(query: String): Flow<List<CachedTrack>>

    @Query("SELECT * FROM cached_tracks WHERE id = :trackId")
    fun getTrackById(trackId: Long): Flow<CachedTrack?>

    @Query("SELECT * FROM cached_tracks WHERE isFavorite = 1")
    fun getFavoriteTracks(): Flow<List<CachedTrack>>

    @Query("UPDATE cached_tracks SET isFavorite = :isFavorite WHERE id = :trackId")
    suspend fun updateFavoriteStatus(trackId: Long, isFavorite: Boolean)
}