package com.ldrconnect.app.domain.model

data class Moment(
    val id: String = "",
    val imageUrl: String = "",
    val thumbnailUrl: String? = null,
    val caption: String = "",
    val uploadedBy: String = "",
    val timestamp: Long = 0L
)
