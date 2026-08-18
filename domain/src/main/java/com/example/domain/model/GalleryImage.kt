package com.example.domain.model

data class GalleryImage(
    val id: Long,
    val uriString: String,
    val dateAdded: Long,
    val hasFace: Boolean? = null // null = not yet scanned, true/false = scanned result
)