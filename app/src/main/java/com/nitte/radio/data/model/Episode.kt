package com.nitte.radio.data.model

data class Episode(
    val id: String,
    val title: String,
    val showName: String,
    val host: String,
    val durationText: String,
    val durationMs: Long,
    val description: String,
    val audioUrl: String,
    val rawResName: String? = null,
    val imageUrl: String,
    val category: String, // e.g., "Fests", "Placements", "Tech", "Campus Stories"
    val dateText: String,
    val isDownloaded: Boolean = false,
    val isSaved: Boolean = false,
    val localFilePath: String? = null,
    val fileSizeMb: Double = 12.0
)
