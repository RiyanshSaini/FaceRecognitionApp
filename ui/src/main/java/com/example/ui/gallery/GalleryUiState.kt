package com.example.ui.gallery

import com.example.domain.model.GalleryImage

sealed class GalleryUiState {
    object Loading : GalleryUiState()
    data class Success(val images: List<GalleryImage>) : GalleryUiState()
    data class Error(val message: String) : GalleryUiState()
    object Empty : GalleryUiState() // no images found on device at all
}