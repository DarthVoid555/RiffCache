package com.example.riffcache.data.repository

import com.example.riffcache.data.local.TrackDao
import com.example.riffcache.data.model.CachedTrack
import com.example.riffcache.data.model.Result
import com.example.riffcache.data.model.toCachedEntity
import com.example.riffcache.data.remote.DeezerApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class TrackRepository(
    private val dao: TrackDao,
    private val api: DeezerApi
) {
    fun getTracks(query: String): Flow<List<CachedTrack>> = flow {
        emitAll(dao.getTracksByQuery(query))
    }

    fun getTrackById(trackId: Long): Flow<CachedTrack?> = dao.getTrackById(trackId)

    suspend fun refresh(query: String): Result<Unit> {
        return try {
            val response = api.searchTracks(query)
            val entities = response.data.map { it.toCachedEntity(query) }
            dao.insertTracks(entities)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Ошибка сети")
        }
    }

    fun getFavorites(): Flow<List<CachedTrack>> = dao.getFavoriteTracks()

    suspend fun setFavorite(id: Long, isFavorite: Boolean) =
        dao.updateFavoriteStatus(id, isFavorite)
}