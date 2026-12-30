package com.example.data

import com.example.model.SavedPlace
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavedPlaceRepository(private val dao: SavedPlaceDao) {
    val savedPlaces: Flow<List<SavedPlace>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun savePlace(place: SavedPlace): Long = dao.insert(place.toEntity())

    suspend fun updatePlace(place: SavedPlace) = dao.update(place.toEntity())

    suspend fun deletePlace(id: Long) = dao.deleteById(id)
}
