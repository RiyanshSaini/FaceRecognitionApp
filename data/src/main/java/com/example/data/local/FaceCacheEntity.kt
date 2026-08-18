package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "face_cache")
data class FaceCacheEntity(
    @PrimaryKey val imageId: Long,
    val hasFace: Boolean,
    val dateAdded: Long
)