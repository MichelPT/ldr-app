package com.ldrconnect.app.ui.moments

import com.ldrconnect.app.domain.model.Moment

data class MomentsState(
    val moments: List<Moment> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isUploading: Boolean = false
)
