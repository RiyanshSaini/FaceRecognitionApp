package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FaceCacheDao {

    @Query("SELECT * FROM face_cache WHERE imageId = :imageId AND dateAdded = :dateAdded LIMIT 1")
    suspend fun getCachedResult(imageId: Long, dateAdded: Long): FaceCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(entity: FaceCacheEntity)

    @Query("SELECT * FROM face_cache")
    suspend fun getAllCached(): List<FaceCacheEntity>
}