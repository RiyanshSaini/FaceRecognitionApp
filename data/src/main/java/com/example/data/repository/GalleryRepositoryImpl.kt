package com.example.data.repository

import android.net.Uri
import com.example.data.datasource.FaceDetectionDataSource
import com.example.data.local.FaceCacheDao
import com.example.data.local.FaceCacheEntity
import com.example.domain.model.GalleryImage
import com.example.domain.repo.GalleryRepository
import com.example.facerecognitionapp.data.datasource.MediaStoreDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import androidx.core.net.toUri

class GalleryRepositoryImpl(
    private val mediaStoreDataSource: MediaStoreDataSource,
    private val faceDetectionDataSource: FaceDetectionDataSource,
    private val faceCacheDao: FaceCacheDao
) : GalleryRepository {

    override suspend fun getGalleryImages(): List<GalleryImage> = coroutineScope {
        val images = mediaStoreDataSource.queryImages()
        val batchSize = 10

        val results = mutableListOf<GalleryImage>()

        images.chunked(batchSize).forEach { batch ->
            val batchResults = batch.map { image ->
                async(Dispatchers.Default) {
                    resolveFaceStatus(image)
                }
            }
            results.addAll(batchResults.awaitAll())
        }

        results
    }

    private suspend fun resolveFaceStatus(image: GalleryImage): GalleryImage {
        // 1. Check cache first — avoids re-running ML Kit if we already scanned this photo
        val cached = faceCacheDao.getCachedResult(image.id, image.dateAdded)
        if (cached != null) {
            return image.copy(hasFace = cached.hasFace)
        }

        // 2. Not cached — run actual ML Kit detection
        val hasFace = faceDetectionDataSource.hasFace(image.uriString.toUri())

        // 3. Write result to cache for next time
        faceCacheDao.insertResult(
            FaceCacheEntity(
                imageId = image.id,
                hasFace = hasFace,
                dateAdded = image.dateAdded
            )
        )

        return image.copy(hasFace = hasFace)
    }
}