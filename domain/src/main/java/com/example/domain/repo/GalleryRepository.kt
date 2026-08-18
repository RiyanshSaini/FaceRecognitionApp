package com.example.domain.repo

import com.example.domain.model.GalleryImage

interface GalleryRepository {
    suspend fun getGalleryImages(): List<GalleryImage>
}