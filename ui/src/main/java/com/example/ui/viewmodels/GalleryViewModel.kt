package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.GalleryImage
import com.example.domain.repo.GalleryRepository
import com.example.ui.gallery.GalleryFilter
import com.example.ui.gallery.GalleryUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GalleryViewModel(
    private val galleryRepository: GalleryRepository
) : ViewModel() {

    private var allImages: List<GalleryImage> = emptyList()
    private val _uiState = MutableStateFlow<GalleryUiState>(GalleryUiState.Loading)
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    private val _currentFilter = MutableStateFlow(GalleryFilter.ALL)
    val currentFilter: StateFlow<GalleryFilter> = _currentFilter.asStateFlow()

    init {
        loadImages()
    }

    private fun loadImages() {
        viewModelScope.launch {
            _uiState.value = GalleryUiState.Loading
            try {
                allImages = galleryRepository.getGalleryImages()
                applyFilter()
            } catch (e: Exception) {
                _uiState.value = GalleryUiState.Error(e.message ?: "Failed to load images")
            }
        }
    }

    fun setFilter(filter: GalleryFilter) {
        _currentFilter.value = filter
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = when (_currentFilter.value) {
            GalleryFilter.ALL -> allImages
            GalleryFilter.FACES_ONLY -> allImages.filter { it.hasFace == true }
        }

        _uiState.value = if (filtered.isEmpty()) {
            GalleryUiState.Empty
        } else {
            GalleryUiState.Success(filtered)
        }
    }


    fun retryLoadImages() {
        loadImages()
    }
}