package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.PlaceCategory
import com.example.model.SavedPlace

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val categoryName: String,
    val latitude: Double,
    val longitude: Double,
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun SavedPlaceEntity.toDomain(): SavedPlace = SavedPlace(
    id = id,
    title = title,
    description = description,
    category = PlaceCategory.fromName(categoryName),
    latitude = latitude,
    longitude = longitude,
    createdAtMillis = createdAtMillis
)

fun SavedPlace.toEntity(): SavedPlaceEntity = SavedPlaceEntity(
    id = id,
    title = title,
    description = description,
    categoryName = category.name,
    latitude = latitude,
    longitude = longitude,
    createdAtMillis = createdAtMillis
)
